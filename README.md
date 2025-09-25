# Quarkus-kafka

Aplicação de entrega de comida para restaurantes.

## Arquitetura

É uma arquitetura de **Microservices** composta pelos seguintes serviços:

- **Pedidos**  
  Contém informações do cardápio e dos pedidos realizados.  
  Porta padrão: **8080**

- **Pagamentos**  
  Permite a confirmação de um pagamento.  
  Porta padrão: **8081**

- **Nota Fiscal**  
  Gera XMLs de notas fiscais na saída padrão.  
  Porta padrão: **8082**

## Executar o Kafka

O arquivo `docker-compose.yml` contém uma configuração de Kafka, cuja porta para conexões externas ao container é **9094**.

Para executar o Kafka, abra um terminal na raiz do projeto e rode:

```bash
docker compose up
