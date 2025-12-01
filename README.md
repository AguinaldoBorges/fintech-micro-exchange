# Fintech Micro-Exchange

**Conversão BRL → USD com taxa real + 0.5% de spread em tempo real**  
**Full-stack 100% em Clojure/ClojureScript – Kafka Streams + Cassandra + Re-frame + Tailwind**

![preview](projeto.png)

## Tecnologias usadas (todas em Clojure!)

| Camada       | Tecnologia                     | Motivo |
|--------------|--------------------------------|--------|
| Backend      | Clojure + Http-kit + Compojure | Leve, rápido e imutável |
| Mensageria   | Apache Kafka + Kafka Streams   | Processamento em tempo real |
| Banco        | Cassandra 5.0                  | Escalável, alta disponibilidade |
| Frontend     | ClojureScript + Re-frame + Reagent + Tailwind | 100% Clojure no browser |
| Build        | shadow-cljs +10x               | DevTools insanas |

## Funcionalidades

- Conversão instantânea BRL → USD  
- Taxa de mercado + 0.5% de spread (calculado pelo Kafka Streams)  
- Histórico completo com ordenação por data (mais recente primeiro)  
- Atualização em tempo real (polling 2s – sem recarregar página)  
- Design glassmorphism + gradient + mobile-first  
- CORS configurado – frontend e backend separados

## Como rodar

```bash
# 1. Docker (Kafka + Cassandra)
docker compose up -d

# 2. Backend
cd backend
lein run
# → http://localhost:3000

# 3. Frontend
cd frontend
npx shadow-cljs watch app
# → http://localhost:8280
```
## Endpoints

- POST http://localhost:3000/convert → { "amount": 10000, "from": "BRL", "to": "USD", "rate": 0.185 }
- GET http://localhost:3000/history → últimas 100 conversões

## Preview
preview

## Sobre o projeto
100% Clojure em todas as camadas (raro no Brasil)
Arquitetura de eventos real (Kafka Streams)
Banco NoSQL escalável (Cassandra)
Frontend moderno com Re-frame + Tailwind
Tempo real sem WebSocket (polling inteligente)
Código limpo, funcional e imutável


## Autor
- Aguinaldo Borges
- LinkedIn: [linkedin.com/in/aguinaldo-borges-dev](https://www.linkedin.com/in/aguinaldo-borges-dev/)
- GitHub: [github.com/AguinaldoBorges](https://github.com/AguinaldoBorges)

## Licença
EPL-2.0