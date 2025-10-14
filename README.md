## Run the project for LOCAL or PROD env:
### Default profile is local for changing the profile; please set PROFILE=prod 

## Required Setup:
- Docker
- Docker Compose
- (Optional) Maven ve JDK (if local build is selected.)


## RUN THE PROJECT WITH IMAGE
### DOCKERHUB IMAGE for application:
    docker pull nurdankaraman/broker-app
    docker run -e SPRING_PROFILES_ACTIVE=local -p 8080:8080 nurdankaraman/broker-app
### DOCKERHUB IMAGE for Unit and IT tests:
    docker pull nurdankaraman/broker-app-test
    docker run --rm nurdankaraman/broker-app-test


## RUN THE PROJECT WITH THE SOURCE CODES - GITHUB: 
### Set up Java and Maven
    git clone https://github.com/nurdankaraman/brokerapp.git
    cd brokerapp
    docker-compose up --build
### if you have faced any problem in your local environment while running the application;
### Clean the app and build it again
    ./mvnw clean package -DskipTests
### remove old containers and volumes
    docker-compose down -v
### Build image again
    docker-compose build --no-cache
### compose up again.
    docker-compose up


## RUN THE PROJECT VIA POSTMAN
### Postman: Authorization  → Basic Auth → username/password gir (admin/admin123)


## SWAGGER:
### URL: http://localhost:8081/swagger-ui/index.html
### Authorize username: admin  and password:admin123


    
    
    

    
