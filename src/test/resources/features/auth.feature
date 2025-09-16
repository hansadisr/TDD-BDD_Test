Feature: Auth
  As a user I want to sign up and log in

  Scenario: Signup creates a user
    When I POST "/api/auth/signup" with json:
      """
      { "name":"Thushan","email":"bdd@river.lk","password":"Strong#123" }
      """
    Then the response status should be 201
    And the json path "$.userId" should exist

  Scenario: Login returns a token
    Given a user exists via signup:
      """
      { "name":"Thushan","email":"bdd2@river.lk","password":"Strong#123" }
      """
    When I POST "/api/auth/login" with json:
      """
      { "email":"bdd2@river.lk","password":"Strong#123" }
      """
    Then the response status should be 200
    And the json path "$.token" should exist
