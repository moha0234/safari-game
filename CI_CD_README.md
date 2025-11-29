# CI/CD Pipeline for Safari Game

This document explains the Continuous Integration and Continuous Deployment setup for the Safari Game project using GitLab CI/CD.

## CI Pipeline

The CI pipeline runs automatically on:
- Every push to the main/master branch
- Every merge request targeting the main/master branch

### What the CI Pipeline Does

1. **Build Stage**:
   - Checks out the code
   - Sets up Java 11
   - Builds the project with Gradle

2. **Test Stage**:
   - Runs all unit tests
   - Generates JUnit test reports

3. **Package Stage**:
   - Creates a JAR file
   - Stores the JAR as an artifact
   - Only runs on main/master branch

### Viewing CI Results

You can see the results of the CI pipeline in the "CI/CD → Pipelines" section of your GitLab project.

## CD Pipeline (Release Process)

The CD pipeline runs when you create and push a new tag.

### What the CD Pipeline Does

1. Creates a JAR file
2. Stores the JAR as a permanent artifact
3. Manual trigger required for safety

### Creating a Release

To create a new release:

```bash
# Tag the commit
git tag v1.0.0

# Push the tag
git push origin v1.0.0
```

After pushing the tag, go to "CI/CD → Pipelines" in GitLab and manually approve the release job.

## Local Development

For local development, you can run the same commands that the CI pipeline runs:

```bash
# Build the project
./gradlew build

# Run tests
./gradlew test

# Create JAR
./gradlew jar
```

## Troubleshooting

If the CI/CD pipeline fails:

1. Check the error messages in the GitLab CI/CD job logs
2. Ensure all tests pass locally before pushing
3. Verify that the Gradle wrapper is committed to the repository
4. Make sure the JAR file is being generated in the expected location

## Customizing the Pipeline

To modify the CI/CD pipeline:

1. Edit the `.gitlab-ci.yml` file at the root of your repository
2. Consider adding environment-specific builds (staging, production, etc.)
3. You can add additional stages like deploy, integration testing, etc. 