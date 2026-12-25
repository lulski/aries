# These were created by hand in the AWS console; adopt them instead of recreating.
# Safe to delete this file after the first successful apply.

import {
  to = aws_iam_openid_connect_provider.github
  id = "arn:aws:iam::816280282014:oidc-provider/token.actions.githubusercontent.com"
}

import {
  to = aws_iam_role.github_deploy
  id = "GitHubActionsDeployRole"
}

import {
  to = aws_iam_role_policy.github_deploy
  id = "GitHubActionsDeployRole:GitHubActionsDeployRolePolicy"
}
