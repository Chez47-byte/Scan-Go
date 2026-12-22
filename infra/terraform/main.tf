terraform {
  required_version = ">= 1.7.0"
  required_providers {
    aws = { source = "hashicorp/aws", version = "~> 5.0" }
  }
}

provider "aws" {
  region = var.aws_region
}

module "vpc" { source = "./modules/vpc" }
module "rds" { source = "./modules/rds" }
module "elasticache" { source = "./modules/elasticache" }
module "s3" { source = "./modules/s3" }
module "ecs" { source = "./modules/ecs" }
module "alb" { source = "./modules/alb" }
