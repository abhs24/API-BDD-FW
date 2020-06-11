def mvnCommandLine = "mvn -f pom.xml clean org.jacoco:jacoco-maven-plugin:prepare-agent"
                    
pipeline {
    agent {label 'master'}
    tools {
        maven 'maven'
        jdk 'openjdk11'
    }
    stages {        
        stage ('Checkout') {
            steps {
                script{
                    gitVars = git branch: '${branch}', credentialsId: 'jenkins-gitlab-ssh-key', url: 'ssh://git@wql1mltiapp01.vitalps.com:1337/test-engineering/rest-api-bdd-framework.git'
                    GIT_COMMIT = gitVars.GIT_COMMIT.substring(0,11) // get only the first 11 chars of the git commit (to match Bitbucket display)
                }
            }
        }
        stage ('Build') {
            steps {
                script{
                    if (env.branch.toLowerCase().contains("master")){
                        echo "mvn will 'deploy' i.e. push to Nexus"
                        mvnCommandLine = mvnCommandLine + " deploy"
                    } else {
                        echo "building develop branch, no push to nexus"
                        mvnCommandLine = mvnCommandLine + " deploy"
                    }
                }
            	sh "${mvnCommandLine}"
            }
        }
		stage ('sonar scan') {
        	when { environment name: 'SONAR_SCAN', value: 'true' } 
        	steps {
	        	withCredentials([string(credentialsId: "sonar_token", variable: 'sonar_token')])
	           	{
	        		sh '''
	        			mvn -f pom.xml sonar:sonar -Dsonar.host.url=${SONAR_URL} -Dsonar.login=${sonar_token} -Dsonar.projectName=selenium-framework-core -Dsonar.projectVersion=${branch}
					'''
				}
			}
		}
    } //stages
    post { 
       always { 
          cleanWs()
          script{
          		mailRecipients =  'vzodge@tsys.com'
				jobName =  currentBuild.fullDisplayName
			    status = currentBuild.currentResult
			    params = currentBuild.buildVariables
			    sh "echo ${status}"
			    sh "echo ${params}"
			    
			}
			 emailext body: '''${SCRIPT, template="groovy-html.template"}''',         
					mimeType: 'text/html',
					subject: "[Jenkins] POST Build status : ${status} :: ${jobName} ",
					to: "${mailRecipients}",
					replyTo: "${mailRecipients}",
					recipientProviders: [[$class: 'CulpritsRecipientProvider']]
        }
    }
}
