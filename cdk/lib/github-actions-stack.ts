import * as cdk from 'aws-cdk-lib';
import * as iam from 'aws-cdk-lib/aws-iam';
import * as eks from 'aws-cdk-lib/aws-eks';
import * as ecr from 'aws-cdk-lib/aws-ecr';
import { Construct } from 'constructs';

interface GitHubActionsStackProps extends cdk.StackProps {
  repository: ecr.Repository;
  cluster: eks.Cluster;
  githubOrg: string;
  githubRepo: string;
}

export class GitHubActionsStack extends cdk.Stack {
  constructor(scope: Construct, id: string, props: GitHubActionsStackProps) {
    super(scope, id, props);

    const oidcProvider = new iam.OpenIdConnectProvider(this, 'GitHubOidcProvider', {
      url: 'https://token.actions.githubusercontent.com',
      clientIds: ['sts.amazonaws.com'],
    });

    const role = new iam.Role(this, 'GitHubActionsRole', {
      roleName: 'GitHubActionsRole',
      assumedBy: new iam.WebIdentityPrincipal(oidcProvider.openIdConnectProviderArn, {
        StringEquals: {
          'token.actions.githubusercontent.com:aud': 'sts.amazonaws.com',
        },
        StringLike: {
          'token.actions.githubusercontent.com:sub': `repo:${props.githubOrg}/${props.githubRepo}:ref:refs/heads/main`,
        },
      }),
    });

    props.repository.grantPullPush(role);

    role.addToPolicy(new iam.PolicyStatement({
      actions: ['ecr:GetAuthorizationToken'],
      resources: ['*'],
    }));

    role.addToPolicy(new iam.PolicyStatement({
      actions: ['eks:DescribeCluster'],
      resources: [props.cluster.clusterArn],
    }));

    new eks.CfnAccessEntry(this, 'GitHubActionsAccessEntry', {
      clusterName: props.cluster.clusterName,
      principalArn: role.roleArn,
      accessPolicies: [
        {
          accessScope: { type: 'namespace', namespaces: ['default'] },
          policyArn: 'arn:aws:eks::aws:cluster-access-policy/AmazonEKSEditPolicy',
        },
      ],
      type: 'STANDARD',
    });

    new cdk.CfnOutput(this, 'GitHubActionsRoleArn', {
      value: role.roleArn,
      description: 'Add this value as the AWS_ROLE_ARN secret in your GitHub repository settings',
    });
  }
}
