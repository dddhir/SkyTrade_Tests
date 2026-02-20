package gatling;


import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;


public class AuthSmokeTest extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    ScenarioBuilder authFlow = scenario("Authentication Smoke Test")
            .exec(
                    http("Login Page")
                            .get("/login")
                            .check(status().in(200, 302))
            )
            .pause(1)
            .exec(
                    http("Login Request")
                            .post("/login")
                            .formParam("username", "operator1")
                            .formParam("password", "operator1")
                            .check(status().in(200, 302))
            );

    {
        setUp(
                authFlow.injectOpen(atOnceUsers(1))
        ).protocols(httpProtocol)
                .assertions(
                        global().failedRequests().count().is(0L),
                        global().responseTime().max().lt(2000)
                );
    }
}
