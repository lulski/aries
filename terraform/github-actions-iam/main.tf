# Bootstrap stack: lets GitHub Actions deploy terraform/backend-single-ec2.
# Apply this LOCALLY with admin credentials (CI cannot create its own role).
# Prerequisite: terraform/s3 (state bucket + lock table) is already applied.

provider "aws" {
  region = var.region
}

terraform {
  backend "s3" {
    bucket = "aries-tf-state"
    key    = "global/github-actions-iam/terraform.tfstate"
    region = "ap-southeast-2"

    dynamodb_table = "aries-tf-state-locks"
    encrypt        = true
  }
}

data "aws_caller_identity" "current" {}

locals {
  account_id = data.aws_caller_identity.current.account_id
}

# --- GitHub OIDC provider (already exists; adopted via imports.tf) ---
resource "aws_iam_openid_connect_provider" "github" {
  url             = "https://token.actions.githubusercontent.com"
  client_id_list  = ["sts.amazonaws.com"]
  thumbprint_list = ["ab9d0263244dd0326eb67015705a667e79cfe998"]
}

# --- Role assumed by the deploy workflow (already exists; adopted via imports.tf) ---
resource "aws_iam_role" "github_deploy" {
  name        = "GitHubActionsDeployRole"
  description = "for project ${var.github_repo}"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Federated = aws_iam_openid_connect_provider.github.arn }
      Action    = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "token.actions.githubusercontent.com:aud" = "sts.amazonaws.com"
          "token.actions.githubusercontent.com:sub" = "repo:${var.github_repo}:environment:${var.github_environment}"
        }
      }
    }]
  })
}

# Everything `terraform apply` in backend-single-ec2 needs, and no more.
resource "aws_iam_role_policy" "github_deploy" {
  name = "GitHubActionsDeployRolePolicy"
  role = aws_iam_role.github_deploy.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      # Remote state
      {
        Sid      = "TfStateList"
        Effect   = "Allow"
        Action   = ["s3:ListBucket", "s3:GetBucketLocation"]
        Resource = "arn:aws:s3:::${var.tf_state_bucket}"
      },
      {
        Sid      = "TfStateObjects"
        Effect   = "Allow"
        Action   = ["s3:GetObject", "s3:PutObject", "s3:DeleteObject"]
        Resource = "arn:aws:s3:::${var.tf_state_bucket}/${var.tf_state_key_prefix}/*"
      },
      {
        Sid      = "TfStateLock"
        Effect   = "Allow"
        Action   = ["dynamodb:DescribeTable", "dynamodb:GetItem", "dynamodb:PutItem", "dynamodb:DeleteItem"]
        Resource = "arn:aws:dynamodb:${var.region}:${local.account_id}:table/${var.tf_lock_table}"
      },

      # Jar bucket: full control, but only of this one bucket
      {
        Sid    = "JarBucket"
        Effect = "Allow"
        Action = ["s3:*"]
        Resource = [
          "arn:aws:s3:::${var.jar_bucket}",
          "arn:aws:s3:::${var.jar_bucket}/*",
        ]
      },

      # EC2 instance, security group, key pair. EC2 Describe* cannot be
      # resource-scoped, so lock everything to the deploy region instead.
      {
        Sid    = "Ec2"
        Effect = "Allow"
        Action = [
          "ec2:Describe*",
          "ec2:RunInstances",
          "ec2:TerminateInstances",
          "ec2:StartInstances",
          "ec2:StopInstances",
          "ec2:ModifyInstanceAttribute",
          "ec2:ModifyInstanceCreditSpecification",
          "ec2:CreateTags",
          "ec2:DeleteTags",
          "ec2:CreateSecurityGroup",
          "ec2:DeleteSecurityGroup",
          "ec2:AuthorizeSecurityGroupIngress",
          "ec2:AuthorizeSecurityGroupEgress",
          "ec2:RevokeSecurityGroupIngress",
          "ec2:RevokeSecurityGroupEgress",
          "ec2:ImportKeyPair",
          "ec2:DeleteKeyPair",
          "ec2:AssociateIamInstanceProfile",
          "ec2:DisassociateIamInstanceProfile",
          "ec2:ReplaceIamInstanceProfileAssociation",
          "ec2:AllocateAddress",
          "ec2:ReleaseAddress",
          "ec2:AssociateAddress",
          "ec2:DisassociateAddress",
        ]
        Resource = "*"
        Condition = {
          StringEquals = { "aws:RequestedRegion" = var.region }
        }
      },

      # IAM role / policy / instance profile that the EC2 instance uses
      {
        Sid    = "Ec2InstanceIam"
        Effect = "Allow"
        Action = [
          "iam:GetRole",
          "iam:CreateRole",
          "iam:DeleteRole",
          "iam:TagRole",
          "iam:UntagRole",
          "iam:UpdateAssumeRolePolicy",
          "iam:ListRolePolicies",
          "iam:ListAttachedRolePolicies",
          "iam:ListInstanceProfilesForRole",
          "iam:AttachRolePolicy",
          "iam:DetachRolePolicy",
          "iam:GetPolicy",
          "iam:CreatePolicy",
          "iam:DeletePolicy",
          "iam:TagPolicy",
          "iam:GetPolicyVersion",
          "iam:ListPolicyVersions",
          "iam:CreatePolicyVersion",
          "iam:DeletePolicyVersion",
          "iam:GetInstanceProfile",
          "iam:CreateInstanceProfile",
          "iam:DeleteInstanceProfile",
          "iam:TagInstanceProfile",
          "iam:AddRoleToInstanceProfile",
          "iam:RemoveRoleFromInstanceProfile",
        ]
        Resource = [
          "arn:aws:iam::${local.account_id}:role/${var.ec2_role_name}",
          "arn:aws:iam::${local.account_id}:policy/${var.ec2_policy_name}",
          "arn:aws:iam::${local.account_id}:instance-profile/${var.ec2_instance_profile_name}",
        ]
      },
      {
        Sid      = "PassEc2Role"
        Effect   = "Allow"
        Action   = "iam:PassRole"
        Resource = "arn:aws:iam::${local.account_id}:role/${var.ec2_role_name}"
        Condition = {
          StringEquals = { "iam:PassedToService" = "ec2.amazonaws.com" }
        }
      },
    ]
  })
}

output "github_deploy_role_arn" {
  description = "Put this in the AWS_ROLE_ARN secret of the GitHub deploy environment (default: prod)"
  value       = aws_iam_role.github_deploy.arn
}
