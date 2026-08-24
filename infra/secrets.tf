# Generated once per apply. These are baked into the EC2 instance's user
# data script (visible via the instance metadata service to anything
# running on the instance) - acceptable for a short-lived demo, but not
# how you'd handle secrets for a real production deployment (that would
# use Secrets Manager or SSM Parameter Store instead).

resource "random_password" "db_password" {
  length  = 24
  special = false
}

resource "random_password" "db_root_password" {
  length  = 24
  special = false
}

resource "random_password" "jwt_secret" {
  length  = 48
  special = false
}
