steps to run app:
1. check whether redis, RabbitMQ are running or not through Docker. Ifn't run it.
2. discovery-service
3. other services
4. api-gateway
5. frontend npm module

eg. for registration and login
1. check whether redis, RabbitMQ are running or not through Docker. Ifn't run it.
2. discovery-service
3. user-service
4. notification-service
5. api-gateway
6. frontend npm module
  

POSTMAN checking:
{HTTP_method}: {api-gateway_URL}/{specific-api}

eg.,for registration and login
  POST: http://localhost:8080/api/auth/register
  POST: http://localhost:8080/api/auth/login

  frontend discovers the microservices through api-gateway
