pipeline {
  agent any
  parameters {
    choice(name: 'SUITE', choices: ['smoke', 'regression'], description: 'TestNG group')
    booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Run headless Chrome')
  }
  stages {
    stage('Build & Test') {
      steps {
        sh "mvn clean test -Dgroups=${params.SUITE} -Dheadless=${params.HEADLESS}"
      }
    }
  }
  post {
    always {
      junit 'target/surefire-reports/junitreports/*.xml'
      archiveArtifacts artifacts: 'target/extent-reports/**, target/surefire-reports/**', allowEmptyArchive: true
    }
  }
}
