variable "region" {
  description = "AWS region"
  type        = string
  default     = "ap-southeast-2"
}

variable "github_repo" {
  description = "GitHub repository (owner/name) allowed to assume the deploy role"
  type        = string
  default     = "lulski/aries"
}

variable "github_environment" {
  description = "GitHub Actions environment the deploy job must run in"
  type        = string
  default     = "prod"
}

variable "tf_state_bucket" {
  description = "S3 bucket holding Terraform state (created by terraform/s3)"
  type        = string
  default     = "aries-tf-state"
}

variable "tf_lock_table" {
  description = "DynamoDB table used for Terraform state locking (created by terraform/s3)"
  type        = string
  default     = "aries-tf-state-locks"
}

variable "tf_state_key_prefix" {
  description = "State key prefix of the stack the role deploys"
  type        = string
  default     = "global/backend-single-ec2"
}

variable "jar_bucket" {
  description = "S3 bucket backend-single-ec2 creates for the Spring Boot jar"
  type        = string
  default     = "aries-springboot-jar"
}

# Names of IAM resources created by backend-single-ec2; the deploy role may manage only these.
variable "ec2_role_name" {
  type    = string
  default = "ec2-s3-read-role"
}

variable "ec2_policy_name" {
  type    = string
  default = "ec2-s3-read-access"
}

variable "ec2_instance_profile_name" {
  type    = string
  default = "ec2-s3-read-profile"
}
