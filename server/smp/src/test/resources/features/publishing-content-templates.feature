@publishing @smoke @fast
Feature: Reusable content templates

  Background:
    Given an authorized workspace member exists

  @must-have
  Scenario: Member creates a reusable content template
    When the client creates template "Weekly post" with text "Main content", CTA "Read more", and signature "Profile Tailors"
    Then the content template response status should be 201
    And the content template name should be "Weekly post"

  @must-have
  Scenario: Member lists content templates in the active workspace
    Given a content template named "Weekly post" with body "Main content" exists
    When the client lists content templates
    Then the content template response status should be 200
    And the content template list should contain 1 item

  @must-have
  Scenario: Member updates a content template
    Given a content template named "Weekly post" with body "Main content" exists
    When the client updates the content template name to "Updated post" and body to "Updated content"
    Then the content template response status should be 200
    And the content template name should be "Updated post"

  @must-have
  Scenario: Member deletes a content template
    Given a content template named "Temporary post" with body "Remove me" exists
    When the client deletes the content template
    Then the content template response status should be 204

  @must-have
  Scenario: Blank required content is rejected
    When the client creates a content template named " " with body " " and no optional fields
    Then the content template response status should be 400

  @must-have
  Scenario: Malformed template identifier is rejected
    When the client updates a content template with an invalid identifier
    Then the content template response status should be 400

  @must-have
  Scenario: Oversized template content returns a stable problem detail
    When the client creates a content template with body text over the limit
    Then the content template response status should be 400
    And the content template size error should identify field "bodyText" with limit 10000

  @must-have
  Scenario: Oversized whitespace-only content returns a stable size problem detail
    When the client creates a content template with whitespace-only body text over the limit
    Then the content template response status should be 400
    And the content template size error should identify field "bodyText" with limit 10000

  @must-have
  Scenario: Oversized template update returns a stable problem detail
    Given a content template named "Weekly post" with body "Main content" exists
    When the client updates a content template with body text over the limit
    Then the content template response status should be 400
    And the content template size error should identify field "bodyText" with limit 10000

  @must-have
  Scenario: Workspace template quota returns a conflict problem detail
    Given the active workspace has the maximum number of content templates
    When the client creates template "Weekly post" with text "Main content", CTA "Read more", and signature "Profile Tailors"
    Then the content template response status should be 409
    And the content template quota error should report a limit of 100

  @must-have
  Scenario: Member cannot read templates from another workspace
    Given a content template named "Private to this workspace" with body "Workspace content" exists
    When the client lists content templates in workspace "10000000-0000-4000-8000-000000000003"
    Then the content template response status should be 403