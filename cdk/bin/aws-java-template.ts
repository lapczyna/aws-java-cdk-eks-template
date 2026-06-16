#!/usr/bin/env node
import * as cdk from 'aws-cdk-lib';
import { EcrStack } from '../lib/ecr-stack';
import { EksStack } from '../lib/eks-stack';
import { GitHubActionsStack } from '../lib/github-actions-stack';

const app = new cdk.App();

const githubOrg = app.node.tryGetContext('github-org') as string;
const githubRepo = app.node.tryGetContext('github-repo') as string;

if (!githubOrg) {
  throw new Error('Set "github-org" in cdk/cdk.json context to your GitHub username or org name');
}

const env = {
  account: process.env.CDK_DEFAULT_ACCOUNT,
  region: process.env.CDK_DEFAULT_REGION ?? 'eu-central-1',
};

const ecrStack = new EcrStack(app, 'AwsJavaTemplateEcrStack', { env });

const eksStack = new EksStack(app, 'AwsJavaTemplateEksStack', {
  env,
  repository: ecrStack.repository,
});

new GitHubActionsStack(app, 'AwsJavaTemplateGitHubActionsStack', {
  env,
  repository: ecrStack.repository,
  cluster: eksStack.cluster,
  githubOrg,
  githubRepo,
});
