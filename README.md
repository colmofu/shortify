# 🩳 Shortify!

## Task Background

The goal is to build an MVP solution for a URL shortener.
The MVP solution should consist of two main requests:

1. A client sends a long URL to the API, and is returned a shortened URL.
2. A client provides a shortened URL, and the original resolved URL is returned.
    - By assumption, the API should also return a reasonable error message if a "shortened" URL is provided with some
      sort of hash or identifier which doesn't correspond to any long URL.  

### _Important Other Considerations_

- Think production-ready API - what sort of considerations does that entail?
  - Scalability
  - Platform/Environment Independency
  - Performance
- Security, authorization and user registration are out of scope for this MVP. 

## Installation / How to Use

_To be filled out..._

## Design Decisions

The following is a discussion of the relevant tools I chose to use for my implementation of the task.

### Spring Boot

Albeit being new to JVM-based development and not having a full breadth of knowledge of alternative frameworks for API development, 
**Spring Boot** felt like an easy choice for building my microservice API. 
It is clear that I do want to stylize my solution as a microservice, as it seems to be an isolated business case,
would require a database, and I want to scale my costs with the usage of the service. Similarly, I want to integrate
it into my hosting platform (e.g. kubernetes) as an isolated REST API with only its necessary associate components.


One of the attractions of Spring Boot is **Convention over Configuration**, which I think will
aid me in expediting the quick development of a robust, conventional API that follows traditional JVM guidelines,
and allows me to focus on the business logic of my use case.

In my Spring Boot Application, I will have two Endpoint routes (using `shortify.com` as an example base URL):
1. `POST shortify.com/`
2. `GET shortify.com/{short_url}`

The `GET` request should certainly be synchronous. Although `POST` requests
can be either asynchronous or synchronous in my experience, from a user perspective, if I request a short URL, 
I would expect it to be as close to instantaneous as possible. 
Also, the logic should not be too computationally expensive, and should simply be querying a database, 
which leads me to believe that another synchronous call is appropriate. 

### Database - PostgresSQL

We will need a database to store and retrieve information related to resolved or processed URLs. 
I envision a data class for URLs, consisting of three properties: `id`, `long_URL`, `short_URL`. 

For the database, I will choose **PostgreSQL**, as it has a free license, is open source, is relatively
well known and understood amongst developers and data stakeholders alike, and its syntaxes fit 
many database hosting systems.


### Cache/Store - Redis

Although caching can be viewed as overkill for a small MVP solution like the proposed use case,
I feel it is a very important consideration in terms of preparing Shortify to be a scalable, production-ready service. 
By implementing **Redis** at this early stage, we ensure performance and reduce latency for  synchronous requests in our API.

Furthermore, having the option of rate-limiting could be an attractive option as we deal with Redis handles 

Particularly if we later want to add further logic to our MVP solution (user registration, etc.), 
having a cache will enable us the API to be faster than always needing to look commonly accessed data
in the database. 

**Redis** is in my experience the de facto standard when it comes to a cache/store solution. 
I also have read that it has an auto-incrementer solution, which may be particularly useful in 
setting up the incrementation of the unique IDs for the `POST` request. 

### Docker

Docker will be my tool of choice to containerize and package my application into an OCI image,
in order for the application to be platform independent and be ready to be deployed to cloud-based
Development, Integration, and Production environments.

### Monitoring - Prometheus

This is currently a candidate for a possible _next step_. However, I do believe it to be a necessary consideration for
a scalable production API. I would choose to use **Prometheus** as the tool to handle collecting metrics.

Other alternatives which I know to be popular are **Data Dog**, 
which I believe could also be easily integrated if wished.

### Code Quality

Although not a crucial component of the actual API or Microservice architecture, I still find implementing 
code quality checks _early_ in the development lifecycle to be critical to developing a maintainable solution.
With my relevant inexperience in coding in Kotlin and Springboot applications, the full extent of which tools
are available are limited. A brief look into standard pre-commit hooks revealed **`ktlint`** and **`detekt`**
to be commonly-used tools for linting, formatting, and static code analysis.

As such, I have included these two tools in the skeleton framework in my `build.gradle.kts` plugins, as well as 
creating tasks which upon build, 
imports them to the `.git/hooks` via the `scripts/pre-commit` shell script. 

Ideally, these code quality checks would be run in the CI/CD pipeline, along with other checks.
(Other code quality - Sonarqube, Security vulnerability analysis tools, **running tests** - leading me well into... )

### Testing

Although last in the list here, this is in my opinion the **most important** consideration for designing a 
production-ready API, in order to develop robust, trustworthy services for clients. 
Assuming that the tests located within the `./src/test` directory would be imported as part of a 
CI/CD build-and-release pipeline, writing quality test-cases is for me as important as the backend logic itself. 
For the MVP solution, I will write unit and integration tests, covering both positive cases (i.e. successful operations) # 
as well as negative cases (e.g. the client fails to provide the long URL for the `POST` request, 
the client passes a short URL not found in the DB).

A possible next step, following successful deployment to a *Integration/QA* environment, would be to write 
system/api/component tests, which would test the routes from the hosted application in the Integration environment,
to ensure that the application is operating correctly in production-like environments. 

## Next Steps

_To be filled out..._