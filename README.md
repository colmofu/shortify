# 🩳 Shortify!

## Task Background

The goal is to build an MVP solution for a URL shortener.
The MVP solution should consist of two main requests:

1. A client sends a long URL to the API, and is returned a shortened URL.
2. A client provides a shortened URL, and the original resolved URL is returned.
    - By assumption, the API should also return a reasonable error message if a "shortened" URL is provided with some
      sort of hash or identifier which doesn't correspond to any long URL.  

### Important Other Considerations

- Think production-ready API - what sort of considerations does that entail?
  - Scalability
  - Platform/Environment Independency
  - Performance
- Security, authorization and user registration are out of scope for this MVP. 

## Installation / How to Use

This application can be started by using: 

`docker compose up`

which will start three containers, one for the **main app**, and two supporting containers, `postgres` and `redis`.

In addition, one can test the API endpoints using the requests specified in `requests.http`, or using `curl` commands.

### Requirements

Docker is required. Dummy demo values are provided in the docker-compose.yml to run the app locally on port 8080. 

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

Both calls should be (and are) synchronous. I took advantage of built-in packages such as `framework.web` for 
defining the service and controller layers, as well as `jdbc` and `CrudRepository` to access and insert data.

#### Random Identifier Generator (`Sqids`)

There were a number of ways to go in choosing a tool to use here, from the simplicity of `charset.random()` to Base62
encoding. I felt that key considerations, keeping in mind the desire to build towards a production ready API, were:
- _Uniqueness_: every provided URL, assuming it doesn't already have an alias, needs a unique alias (**collisions** prevented).
- _Shortness_: the provided short URL should _actually_ be short.
- _Randomness_: the pattern by which the aliases are generated should not be easy to guess from a user or client.


I decided to use [Sqids](https://sqids.org/) because I felt it was the easiest 
out-of-the-box solution that addressed many of these concerns.
[Sqids](https://sqids.org/) is an open-source library that generates short unique identifiers from integers.
I was aware of the Redis increment tool, which I felt was a good choice in deter
I also considered using a UUID as a unique database identifier, which is quite standard across many production-level
data use cases. Although I would've liked to adhere to this convention,
most of the ready-made third party encoding solutions that I found used Base62 encoding, generating too long of a 
string from the UUID. Therefore, I decided to implement it simply with an incrementing integer number specified, 
handled by the Redis service. This also comes with some disadvantages in terms of potential ability to guess the pattern
(addressed below in Considerations / Next Steps).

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

Furthermore, having the option of rate-limiting could be an attractive option in the future to deal
with potential over-use of the API, in order to manage and control the extent to which the database
receives requests.

Particularly if we later want to add further logic to our MVP solution (user registration, etc.), 
having a cache will enable us the API to be faster than always needing to look commonly accessed data
in the database. 

**Redis** is in my experience the de facto standard when it comes to a cache/store solution. 
It has an auto-incrementer tool, which as mentioned, was used to generate the unique IDs for our created database entities,
helping us to address **atomicity** in terms of unique shortened URLs being created without conflicts or duplications.

### Docker

Docker will be my tool of choice to containerize and package my application into an image,
in order for the application to be platform independent and be ready to be deployed to cloud-based
Development, Integration, and Production environments.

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

Due to not being completely familiar with JVM development, 
and my desire to honour the defined time window for this task,
**I have not written test cases**. However, I would also like to make it clear that this code is clearly 
**not production-ready** without them. Why my choice:

- A desire to only write code, in particular tests, which **I can understand**
- I don't believe using AI generated test-cases is at all good practice, even for unit tests

In lieu of this, I would like to present how I _would_ test for with more time:

#### Unit Tests

Unit tests testing every individual piece of logic. In this case, that would be the 
`UrlController`, `UrlService`, and `UrlRepository` classes and specifically their individual functions.
Any functions that are from dependencies would be mocked with mock return outputs or objects. Important is to 
run assertions against the mock calls and which arguments were passed to the mocked functions. 
Both positive and negative test cases would be written and executed, meaning, code that is expected to cause the function to fail is tested
to ensure it does fail. 

#### Integration Tests

Integration tests testing how the different endpoints and HTTP Request methods react to both *valid* and *invalid* 
test data. What we would be looking for here are the expected response bodies after valid or invalid requests, status codes (200 for successful, 404 for the 
an unfound alias on a GET request for a full URL). Furthermore, integration tests should test data that is passed to the 
API via the POST request are actually stored into the PostgreSQL database, as well as that data retrieved on
the GET request for a full URL matches what is stored in the database.

#### System Tests (out of scope)

A possible next step, following successful deployment to a *Integration/QA* environment, would be to write 
system/api/component tests, which would test the routes from the hosted application in the Integration environment,
to ensure that the application is operating correctly in production-like environments. 

## Considerations / Next Steps

This project was limited in time and scope. Here are briefly some next ideas I have, if I were to continue the project.

I have separated them into two separate but linked themes: 1) on a low-level code / application feature level, 
and 2) on a more global microservice architecture / design level. 
### 1. URL Shortener Application
- #### Input Validation on POST Requests, Sensible Error Messages
  Input validation is mising to block with a 422 error invalid full URLs passed in the request
  body to the POST call. For example, a URL which 
  has special character `$,%,*`. Adding this simple input validation would be a next step, as well as passing
  a sensible error message to the client for this request type, as well as the operation for getting a 
  resolved URL when provided a short URL (e.g. in cases where no full URL exists in the database).
- #### Determining the ID for the `Url` Data Class
  I was a bit uncertain of the exact route to go here, and I felt there were some difficult tradeoffs. On the one hand,
  there were many Base62 encoders third party packages that could encode UUIDs, which would also make it easier to use
  packages like `repository.CrudRepository` (e.g. `save()`) crucial to my solution, 
  making the code even more maintainable and cleaner. However, the generated short URLs were too long for me to 
  believe it was a user-friendly solution. In the end, I decided to use the `StringRedisTemplate` package to increment
  the ID for me, and leave this ID as a number. This had the benefit of keeping every generated alias unique and short,
  and the logic quite simple. However, there is the danger that this is a too easily guessable pattern. Depending on
  the use case, this might be a security risk for the user. It should be investigated how to better obfuscate this
  generation pattern. 
  
- #### Encoding for the Shortened URL
  Here, I used an open-source third party package  `Sqids` to help speed up the development process.
  I was happy to read from its documentation that it determines these aliases uniquely, however, with more time,
  I would look into this package in greater detail to understand how exactly it does this. There are also features 
  such as "alphabet shuffling" which can be used to switch up the pattern by which the aliases are generated. This, 
  and other potential third party packages which provide a similar solution, should be investigated. 
- #### Deletion of aliases (e.g. TTL)
  It could be considered whether aliases should exist forever or should expire after a determined time (TTL). 
  I would say this is a business decision that would be interesting to pursue,
  and for now, I just left a boolean `is_active` flag in the `schema.sql` file, along with an `updated_at`, to show 
  this is an option going forward. 


### 2. API / Microservice

- #### Versioning
  Something I didn't have time to properly investigate and implement for this spring-boot application is versioning,   
  however, this is something yet to be implemented that would need to be before it hits production. 
- #### Monitoring
  Monitoring is a crucial component of any microservice setup. I didn't have time to implement such a solution here, 
  however, I see that there are common tools like **Prometheus** or **Data Dog** which integrate well with Spring-Boot.
  On a similar note, I would investigate further the capabilities of the logging tool, and how one could wrap requests
  in the Spring-Boot application to have a consistent logging of Request method type, the passed parameters, timestamp,
  and other potentially helpful metrics that will ensure debugging is standardized and expedited. 
- #### Environment Configuration
  The application is likely still pinned to mostly local use. Exactly how one defines environment-level configuration
  variables, secrets, and other sensitive information for a Spring-Boot application would still need to be investigated.


