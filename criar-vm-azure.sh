#!/bin/bash
set -e

RESOURCE_GROUP="rg-clyvovet"
LOCATION="brazilsouth"
VM_NAME="vm-clyvovet"
VM_USER="azureuser"
IMAGE="Ubuntu2204"
SIZE="Standard_B1s"

echo "Fazendo login na Azure..."
az account show > /dev/null

echo "Criando Resource Group..."
az group create --name $RESOURCE_GROUP --location $LOCATION

echo "Criando Maquina Virtual Linux..."
az vm create \
  --resource-group $RESOURCE_GROUP \
  --name $VM_NAME \
  --image $IMAGE \
  --size $SIZE \
  --admin-username $VM_USER \
  --generate-ssh-keys \
  --custom-data cloud-init.txt

echo "Abrindo porta 22..."
az vm open-port --resource-group $RESOURCE_GROUP --name $VM_NAME --port 22 --priority 1001

echo "Abrindo porta 8080..."
az vm open-port --resource-group $RESOURCE_GROUP --name $VM_NAME --port 8080 --priority 1002

echo "Abrindo porta 8082..."
az vm open-port --resource-group $RESOURCE_GROUP --name $VM_NAME --port 8082 --priority 1003

echo "Buscando IP publico..."
PUBLIC_IP=$(az vm show --resource-group $RESOURCE_GROUP --name $VM_NAME --show-details --query publicIps --output tsv)

echo "======================================"
echo "VM criada com sucesso!"
echo "IP publico: $PUBLIC_IP"
echo "SSH: ssh $VM_USER@$PUBLIC_IP"
echo "Swagger: http://$PUBLIC_IP:8080/swagger-ui.html"
echo "H2 Console: http://$PUBLIC_IP:8082"
echo "======================================"
