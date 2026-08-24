variable "aws_region" {
  description = "AWS region to deploy into"
  type        = string
  default     = "us-east-1"
}

variable "instance_type" {
  description = "EC2 instance type. t3.small (2GB RAM) rather than t3.micro (1GB) - the build step compiles the app with Maven+JDK inside the container, which exhausted memory on t3.micro. Still very cheap for a short-lived demo (~$0.02/hr)."
  type        = string
  default     = "t3.small"
}

variable "github_repo_url" {
  description = "Public HTTPS URL of the bank-demo GitHub repository, e.g. https://github.com/your-username/bank-demo.git"
  type        = string
}

variable "ssh_allowed_cidr" {
  description = "CIDR block allowed to SSH into the instance. Defaults to open (0.0.0.0/0) for simplicity in a demo account - restrict this to your own IP/32 if you want tighter security."
  type        = string
  default     = "0.0.0.0/0"
}

variable "project_name" {
  description = "Name prefix used for tagging AWS resources"
  type        = string
  default     = "bank-demo"
}
