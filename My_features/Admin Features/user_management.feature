Feature: User Management
  The system allows administrators to manage users by viewing, approving, denying, and creating them.

  Scenario: View all users when no users exist
    Given the users file is empty
    When the admin views all users
    Then the system should display "------ All Registered Users ------"
    And the system should display "No users found."

  Scenario: Approve a pending user successfully
    Given the users file contains:
      | Username | Password | Role   | Gender | Age | Status   | Subscription |
      | alice    | hash     | client | female | 25  | pending  | basic        |
    And the admin enters "alice" to approve
    When the system processes the approval
    Then the system should display "User has been approved successfully."
    And the system should display "User approval changes have been saved successfully."
    And the users file should update the status of "alice" to "accepted"

  Scenario: Deny a user successfully
    Given the users file contains:
      | Username | Password | Role   | Gender | Age | Status   | Subscription |
      | charlie  | hash     | client | male   | 22  | pending  | basic        |
    And the admin enters "charlie" to deny
    When the system processes the denial
    Then the system should display "User has been denied successfully."
    And the users file should update the status of "charlie" to "denied"

  Scenario: Create a new user successfully
    Given the admin enters the following user details:
      | Field        | Value         |
      | Username     | johnDoe       |
      | Password     | secretPass    |
      | Role         | client        |
      | Gender       | male          |
      | Age          | 30            |
      | Subscription | premium       |
    When the system creates the user
    Then the system should display "User created successfully!"
    And the users file should contain:
      | Username | Role   | Gender | Age | Status   | Subscription |
      | johnDoe  | client | male   | 30  | pending  | premium       |

  Scenario: Approve a user not found in the system
    Given the users file contains:
      | Username | Password | Role   | Gender | Age | Status   | Subscription |
      | bob      | hash     | client | male   | 30  | pending  | basic        |
    And the admin enters "alice" to approve
    When the system processes the approval
    Then the system should display "User not found in the system."
    And the users file should remain unchanged
