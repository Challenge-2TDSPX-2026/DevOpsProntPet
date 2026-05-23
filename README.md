# ClyvoVet — API de Gestão Veterinária

## Descrição do Projeto

O ClyvoVet é uma API RESTful desenvolvida para o Challenge FIAP 2026 em parceria com a Clyvo, com o objetivo de resolver o problema da continuidade do cuidado e engajamento na jornada de saúde do pet.

A solução digitaliza e centraliza o gerenciamento de tutores, pets e consultas veterinárias, transformando a jornada de saúde animal de um modelo episódico e reativo para uma experiência contínua, preventiva e integrada.

---

## Benefícios para o Negócio

- **Para o tutor:** Histórico completo do pet em um só lugar, lembretes de consultas e fácil acesso às informações de saúde do animal
- **Para clínicas veterinárias:** Redução do abandono de tratamentos, aumento da fidelização e melhor gestão dos pacientes
- **Para o pet:** Melhor adesão clínica, cuidado preventivo contínuo e qualidade de vida aprimorada
- **Para a Clyvo:** Geração de dados longitudinais de saúde animal, criando um diferencial competitivo e moat de dados no ecossistema veterinário

---

## Desenho Macro da Arquitetura
┌─────────────────────────────────────────────────┐
│                  AZURE CLOUD                    │
│  ┌─────────────────────────────────────────┐   │
│  │         VM Linux (Ubuntu 22.04)         │   │
│  │                                         │   │
│  │  ┌──────────────┐  ┌────────────────┐  │   │
│  │  │  Container   │  │   Container    │  │   │
│  │  │  clyvovet-   │  │   h2-banco     │  │   │
│  │  │     api      │◄─┤  (oscarfonts/  │  │   │
│  │  │  :8080       │  │   h2) :9090    │  │   │
│  │  └──────┬───────┘  └───────┬────────┘  │   │
│  │         │                  │           │   │
│  │  ┌──────▼──────────────────▼────────┐  │   │
│  │  │     Volume Nomeado: h2-dados     │  │   │
│  │  └──────────────────────────────────┘  │   │
│  └─────────────────────────────────────────┘   │
└─────────────────────────────────────────────────┘
▲                    ▲
│                    │
:8080 (API)          :8082 (H2 Console)
│
┌────────┴────────┐
│   Cliente /     │
│   Swagger UI    │
└─────────────────┘

---

## Rotas da API

### Tutores `/tutores`
| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/tutores` | Lista todos os tutores (paginado) |
| GET | `/tutores/{id}` | Busca tutor por ID |
| GET | `/tutores/buscar?nome=` | Busca tutores por nome |
| GET | `/tutores/email/{email}` | Busca tutor por e-mail |
| POST | `/tutores` | Cadastra novo tutor |
| PUT | `/tutores/{id}` | Atualiza dados do tutor |
| DELETE | `/tutores/{id}` | Remove tutor |

### Pets `/pets`
| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/pets` | Lista todos os pets (paginado) |
| GET | `/pets/{id}` | Busca pet por ID |
| GET | `/pets/tutor/{tutorId}` | Lista pets de um tutor |
| GET | `/pets/especie?especie=` | Lista pets por espécie |
| POST | `/pets` | Cadastra novo pet |
| PUT | `/pets/{id}` | Atualiza dados do pet |
| DELETE | `/pets/{id}` | Remove pet |

### Consultas `/consultas`
| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/consultas` | Lista todas as consultas (paginado) |
| GET | `/consultas/{id}` | Busca consulta por ID |
| GET | `/consultas/pet/{petId}` | Lista consultas de um pet |
| GET | `/consultas/status/{status}` | Lista por status (AGENDADA/REALIZADA/CANCELADA) |
| POST | `/consultas` | Agenda nova consulta |
| PUT | `/consultas/{id}` | Atualiza consulta |
| DELETE | `/consultas/{id}` | Remove consulta |

---

## Como Rodar (How To)

### Pré-requisitos
- Docker e Docker Compose instalados
- Git instalado

### 1. Clone o repositório
```bash
git clone https://github.com/Challenge-2TDSPX-2026/DevOpsProntPet.git
cd DevOpsProntPet
```

### 2. Gere o JAR da aplicação
```bash
./mvnw clean package -DskipTests
```

### 3. Suba os containers
```bash
docker compose up -d --build
```

### 4. Acesse a API
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **H2 Console:** http://localhost:8082
- **API Docs:** http://localhost:8080/api-docs

### 5. Pare os containers
```bash
docker compose down
```

---

## 🐳 Dockerfile

```dockerfile
FROM eclipse-temurin:21-jdk-alpine

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

COPY target/clyvovet-0.0.1-SNAPSHOT.jar app.jar

RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## Docker Compose

```yaml
version: '3.8'

services:
  h2-banco:
    image: oscarfonts/h2
    container_name: h2-banco
    ports:
      - "9090:9090"
      - "8082:81"
    volumes:
      - h2-dados:/opt/h2-data
    networks:
      - clyvovet-network
    restart: unless-stopped

  api:
    build: .
    container_name: clyvovet-api
    ports:
      - "8080:8080"
    depends_on:
      - h2-banco
    environment:
      - SPRING_DATASOURCE_URL=jdbc:h2:tcp://h2-banco:9090/h2/data/clyvovet
      - SPRING_DATASOURCE_USERNAME=sa
      - SPRING_DATASOURCE_PASSWORD=
    networks:
      - clyvovet-network
    restart: unless-stopped

volumes:
  h2-dados:
    name: h2-dados

networks:
  clyvovet-network:
    driver: bridge
```

---

## Script Azure CLI

```bash
#!/bin/bash
set -e

RESOURCE_GROUP="rg-clyvovet"
LOCATION="eastus2"
VM_NAME="vm-clyvovet"
VM_USER="Nathan"
IMAGE="Ubuntu2204"
SIZE="Standard_D2s_v3"

echo "Criando Resource Group..."
az group create --name $RESOURCE_GROUP --location $LOCATION

echo "Criando Máquina Virtual Linux..."
az vm create \
  --resource-group $RESOURCE_GROUP \
  --name $VM_NAME \
  --image $IMAGE \
  --size $SIZE \
  --admin-username $VM_USER \
  --generate-ssh-keys \
  --custom-data cloud-init.txt

echo "Abrindo portas..."
az vm open-port --resource-group $RESOURCE_GROUP --name $VM_NAME --port 22 --priority 1001
az vm open-port --resource-group $RESOURCE_GROUP --name $VM_NAME --port 8080 --priority 1002
az vm open-port --resource-group $RESOURCE_GROUP --name $VM_NAME --port 8082 --priority 1003

echo "VM criada com sucesso!"
az vm show --resource-group $RESOURCE_GROUP --name $VM_NAME --show-details --query publicIps --output tsv
```

---

## Integrantes

| Nome | RM |
|------|-----|
|Nathan Gonçalves Pereira Mendes | RM564666 |
|Guilherme Santos Fonseca | RM564232 |
|Gustavo Araujo Da Silva | RM566526 |
|Anthony De Souza Henriques | RM566188 |

---

## Vídeo de Demonstração

https://www.youtube.com/watch?v=jaV12kOKZu8

---

## Repositório GitHub

https://github.com/Challenge-2TDSPX-2026/DevOpsProntPet
