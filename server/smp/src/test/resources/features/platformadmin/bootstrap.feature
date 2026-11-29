@platform-admin @bootstrap @smoke @fast
Feature: Initial platform admin bootstrap
  The first platform owner is invited through terminal output and uses a verified Keycloak account to accept current Terms.

  Scenario: Keycloak verified recipient claims bootstrap and receives the system-attributed owner role
    Given a terminal-issued bootstrap invitation exists for "bootstrap-owner@example.test"
    When the Keycloak verified recipient claims the invitation and accepts current Terms
    Then bootstrap completes without sending a verification email
    And the verified recipient has platform consent and no tenant data
    And the owner grant audit identifies only the system bootstrap actor

  Scenario: A local password cannot substitute for a pending Keycloak session
    Given a terminal-issued bootstrap invitation exists for "bootstrap-owner@example.test"
    When an unauthenticated recipient submits the issued bootstrap token with a local password
    Then the bootstrap request is unauthorized
    And no bootstrap owner or tenant data is created

  Scenario: Bootstrap issuance and status remain private
    When an unauthenticated client requests bootstrap status and issuance
    Then both requests are unauthorized
