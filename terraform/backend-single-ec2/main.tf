provider "aws" {
  region = var.region
}

terraform {
  backend "s3" {
    bucket = "aries-tf-state"
    key    = "global/backend-single-ec2/terraform.tfstate"
    region = "ap-southeast-2"

    dynamodb_table = "aries-tf-state-locks"
    encrypt        = true
  }
}

locals {
  jar_path = "${path.module}/../../backend/build/libs/aries-backend.jar"
  jar_hash = filemd5(local.jar_path)
}

resource "aws_key_pair" "aries" {
  key_name   = "aries-key"
  public_key = coalesce(var.public_key, try(file(pathexpand("~/.ssh/aries-key.pub")), null))
}

resource "aws_security_group" "instance" {
  name = "aries-backend-instance"

  ingress {
    from_port   = var.server_port_backend
    to_port     = var.server_port_backend
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Allow SSH
  ingress {
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

}

resource "aws_instance" "backend" {
  depends_on             = [aws_s3_object.aries_backend_jar]
  instance_type          = "t3.micro"
  ami                    = "ami-010876b9ddd38475e"
  vpc_security_group_ids = [aws_security_group.instance.id]
  key_name               = aws_key_pair.aries.key_name

  iam_instance_profile = aws_iam_instance_profile.ec2_profile.id

  user_data = <<-EOF
                #!/bin/bash
                # jar md5: ${local.jar_hash} (a new jar changes user_data, which replaces the instance)

                #install JRE
                sudo apt-get update
                sudo apt-get install -y openjdk-21-jre-headless
                sudo apt-get install -y unzip curl

                # Install AWS CLI v2
                curl "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o "awscliv2.zip"
                unzip awscliv2.zip
                ./aws/install

                #inject database connection string
                echo 'SPRING_MONGODB_URI="${var.SPRING_MONGODB_URI}"' | sudo tee -a /etc/environment
                echo 'TRACEWAY_BACKEND_TOKEN="${var.TRACEWAY_BACKEND_TOKEN}"' | sudo tee -a /etc/environment
                echo 'TRACEWAY_URL="${var.TRACEWAY_URL}"' | sudo tee -a /etc/environment

                echo -e "Aries Backend:\n" > index.html
                echo -e "Java version: $(java -version 2>&1 | head -n 1)" >> index.html

                #Download Aries-jar
                aws s3 cp s3://aries-springboot-jar/aries_jar /home/ubuntu/aries-backend.jar

                # Install and run the OpenTelemetry Java agent
                mkdir -p /opt/traceway
                curl -fsSL -o /opt/traceway/opentelemetry-javaagent.jar https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar
                export OTEL_SERVICE_NAME=aries-api
                export OTEL_RESOURCE_ATTRIBUTES="service.version=1.0.0"
                export OTEL_EXPORTER_OTLP_ENDPOINT="${var.TRACEWAY_URL}/api/otel"
                export OTEL_EXPORTER_OTLP_PROTOCOL=http/protobuf
                export OTEL_EXPORTER_OTLP_HEADERS="Authorization=Bearer ${var.TRACEWAY_BACKEND_TOKEN}"
                export OTEL_TRACES_EXPORTER=otlp
                export OTEL_METRICS_EXPORTER=none
                export OTEL_LOGS_EXPORTER=otlp

                nohup java -javaagent:/opt/traceway/opentelemetry-javaagent.jar \
                  -jar /home/ubuntu/aries-backend.jar \
                  --server.port=${var.server_port_backend} \
                  --spring.profiles.active=prod > /home/ubuntu/app.log 2>&1 &
    EOF

  user_data_replace_on_change = true

  tags = {
    Name = "aries-backend"
  }
}

# Static public IP: survives instance replacement on every deploy, so the
# MongoDB Atlas IP allowlist only needs this one address.
resource "aws_eip" "backend" {
  domain = "vpc"

  tags = {
    Name = "aries-backend"
  }
}

resource "aws_eip_association" "backend" {
  instance_id   = aws_instance.backend.id
  allocation_id = aws_eip.backend.id
}

output "backend_public_ip" {
  description = "Static IP of the backend; add it to the MongoDB Atlas allowlist"
  value       = aws_eip.backend.public_ip
}

############ JAR start

#https://registry.terraform.io/providers/hashicorp/aws/latest/docs/resources/s3_bucket 
resource "aws_s3_bucket" "aries" {
  bucket = "aries-springboot-jar"
}

resource "aws_s3_object" "aries_backend_jar" {
  bucket = aws_s3_bucket.aries.id
  key    = "aries_jar"
  source = local.jar_path

  # Without this, Terraform never notices a rebuilt jar at the same path.
  source_hash = local.jar_hash
}

# versioning the s3 bucket
#https://registry.terraform.io/providers/hashicorp/aws/latest/docs/resources/s3_bucket_versioning
resource "aws_s3_bucket_versioning" "aries_versioning" {
  bucket = aws_s3_bucket.aries.id
  versioning_configuration {
    status = "Enabled"
  }
}

# encrypt all data written into the bucket, might be useful as it might store passwords etc
resource "aws_s3_bucket_server_side_encryption_configuration" "default" {
  bucket = aws_s3_bucket.aries.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

# IAM roles for EC2 to access jar
resource "aws_iam_role" "ec2_s3_read" {
  name = "ec2-s3-read-role"
  assume_role_policy = jsonencode({
    Version = "2012-10-17",
    Statement = [{
      Effect = "Allow",
      Principal = {
        Service = "ec2.amazonaws.com"
      },
      Action = "sts:AssumeRole"
    }]
  })
}

resource "aws_iam_policy" "s3_read_access" {
  name        = "ec2-s3-read-access"
  description = "Allow EC2 to read objects from aries-springboot-jar"
  policy = jsonencode({
    Version = "2012-10-17",
    Statement = [{
      Effect   = "Allow",
      Action   = ["s3:GetObject"],
      Resource = "${aws_s3_bucket.aries.arn}/*"
    }]
  })
}

resource "aws_iam_role_policy_attachment" "attach_s3_read" {
  role       = aws_iam_role.ec2_s3_read.name
  policy_arn = aws_iam_policy.s3_read_access.arn
}

resource "aws_iam_instance_profile" "ec2_profile" {
  name = "ec2-s3-read-profile"
  role = aws_iam_role.ec2_s3_read.name
}

output "bucket_arn" {
  value = aws_s3_bucket.aries.arn
}
