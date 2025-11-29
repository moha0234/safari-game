# Safari Game - Unit Testing Guide

This document provides instructions on how to run unit tests for the Safari Game project.

## Test Structure

The tests are organized to mirror the package structure of the main code:

- `test/model/` - Tests for model classes (JeepModel, MapModel, etc.)
- `test/view/` - Tests for view classes (JeepView, JeepMenuView, etc.)
- `test/controller/` - Tests for controller classes (JeepController, RoadController, etc.)

## Running Tests

### Using Gradle

The project now includes a Gradle build file to manage dependencies and run tests.

1. Make sure Gradle is installed on your system
2. Run all tests:
   ```
   gradle test
   ```
3. Run a specific test class:
   ```
   gradle test --tests "test.model.JeepModelTest"
   ```

### Using an IDE

If you're using an IDE like IntelliJ IDEA or Eclipse, you can run tests directly:

1. Make sure JUnit and Mockito libraries are on the classpath
2. Right-click on a test class or method and select "Run Test"

## Dependencies

The tests require:
- JUnit 4.13.2
- Mockito 3.12.4

These are automatically managed by Gradle.

## Adding New Tests

When adding new tests:

1. Create a new test class in the appropriate package
2. Follow the naming convention `*Test.java`
3. Use `@Before` for common setup
4. Write test methods with `@Test` annotation

## Test Coverage

The current test suite covers the following functionality:

- JeepModel: Movement, orientation, state transitions
- MapModel: Tile management, road detection
- JeepController: Jeep creation, tour management
- JeepView: Drawing, animation frames
- JeepMenuView: Menu display, interaction
- RoadController: Road building, validation

## Troubleshooting

If tests fail, check:
1. That all dependencies are correctly installed
2. That the test environment is set up correctly
3. That mocks are configured properly for the expected behavior 