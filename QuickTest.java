package gatling;


import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;


public class QuickTest extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json,text/html")
            .userAgentHeader("Gatling-Essential-Test")
            .shareConnections(); // Enable connection sharing and cookie handling

    ScenarioBuilder essentialFlow = scenario("Essential User Flow")
            // Check Auth before Login
            .exec(
                    http("Check Auth - Before Login")
                            .get("/api/webauthn/check-auth")
                            .check(status().is(200))
                            .check(jsonPath("$.authenticated").is("false"))
            )
            .pause(1)



            // Login
            .exec(
                    http("Login")
                            .post("/login")
                            .formParam("username", "operator1")
                            .formParam("password", "operator1")
                            .check(status().in(200, 302))
            )
            .pause(2)

            // Check authentication status (after login)
            .exec(
                    http("Check Auth - After Login")
                            .get("/api/webauthn/check-auth")
                            .check(status().is(200))

            )
            .pause(1)

            // Get operation count (B4UFLY endpoint - no external API needed)
            .exec(
                    http("Get Operation Count")
                            .get("/api/b4ufly/operation/count")
                            .check(status().is(200))
            )
            .pause(1)

            //  Logout
            .exec(
                    http("Logout")
                            .post("/logout")
                            .check(status().in(200, 302))
            )
            .pause(1);


    {
        setUp(
                essentialFlow.injectOpen(
                        rampUsers(50).during(30)
                )
        ).protocols(httpProtocol)
                .assertions(
                        global().failedRequests().count().is(0L),
                        global().responseTime().max().lt(2000)
                );
    }
}
