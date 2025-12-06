#!/bin/bash

# Script para rodar a aplicação Algafood API com perfil dev
echo "🚀 Iniciando Algafood API com perfil DEV..."
mvn spring-boot:run -Dspring-boot.run.profiles=dev
