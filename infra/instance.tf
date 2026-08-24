data "aws_ami" "ubuntu" {
  most_recent = true
  owners      = ["099720109477"] # Canonical

  filter {
    name   = "name"
    values = ["ubuntu/images/hvm-ssd-gp3/ubuntu-noble-24.04-amd64-server-*"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}

resource "aws_instance" "app" {
  ami                    = data.aws_ami.ubuntu.id
  instance_type          = var.instance_type
  key_name               = aws_key_pair.this.key_name
  vpc_security_group_ids = [aws_security_group.app.id]

  root_block_device {
    volume_size = 15 # GB - kept small; Docker build layers + MySQL data need some room
    volume_type = "gp3"
  }

  user_data = templatefile("${path.module}/user_data.sh.tftpl", {
    github_repo_url  = var.github_repo_url
    db_password      = random_password.db_password.result
    db_root_password = random_password.db_root_password.result
    jwt_secret       = random_password.jwt_secret.result
  })

  tags = {
    Name    = "${var.project_name}-instance"
    Project = var.project_name
  }
}
