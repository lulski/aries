variable "server_port_backend" {
  description = "Spring boot app port"
  type        = number
  default     = 8181
}

variable "SPRING_MONGODB_URI" {
  description = "MongoDB Atlas database connection string"
  type        = string
  sensitive   = true
}


variable "public_key" {
  description = "SSH public key for the EC2 key pair. Set via TF_VAR_public_key in CI; falls back to ~/.ssh/aries-key.pub locally."
  type        = string
  default     = null
}

variable "region" {
  description = "AWS region"
  type        = string
  default     = "ap-southeast-2"
}

variable "TRACEWAY_BACKEND_TOKEN" {
  description = "Aries Backend Traceway project ingest token"
  type        = string
  sensitive   = true
}

variable "TRACEWAY_URL" {
  description = "Traceway instance URL"
  type        = string
  default     = "http://localhost:80"
}
