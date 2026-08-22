pipeline {
  agent any
  options {
    timestamps()
    disableConcurrentBuilds()
  }
  environment {
    JAVA_HOME = "${env.JAVA_HOME ?: '/opt/homebrew/opt/openjdk@21'}"
    PATH = "${env.JAVA_HOME}/bin:${env.PATH}"
  }
  stages {
    stage('Backend unit tests') {
      steps {
        dir('backend') {
          sh './mvnw -B test'
        }
      }
    }
    stage('Frontend unit tests') {
      steps {
        dir('frontend') {
          sh 'npm ci'
          sh 'npm test -- --coverage'
          sh 'npm run lint'
          sh 'npm run build'
        }
      }
    }
    stage('Docker images') {
      steps {
        sh 'docker build -t city-event-route-planner:local .'
        sh 'docker build -t city-event-route-web:local frontend'
      }
    }
  }
}
