#!/usr/bin/env node
import * as cdk from 'aws-cdk-lib';
import { EcrStack } from '../lib/ecr-stack';
import { EksStack } from '../lib/eks-stack';

const app = new cdk.App();

const env = {
  account: process.env.CDK_DEFAULT_ACCOUNT,
  region: process.env.CDK_DEFAULT_REGION ?? 'us-east-1',
};

const ecrStack = new EcrStack(app, 'AwsJavaTemplateEcrStack', { env });

new EksStack(app, 'AwsJavaTemplateEksStack', {
  env,
  repository: ecrStack.repository,
});