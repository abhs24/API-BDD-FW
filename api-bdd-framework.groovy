
pipeline
	{
		agent {label 'Agent-4' }
		 tools 
		{ 
			maven 'Jenkins-Maven' 
			jdk 'Jenkins-Java'  
		} 
		stages
		{   
            stage ('Maven Dependency') 
			{
				steps 
				{
					dir("${WORKSPACE}")
					{
						script
						{	
						git credentialsId: '411feda8-7e4e-4bc8-af03-992bb4eb6d1e', url: 'https://github.globalpay.com/test-enablement/api-bdd-framework.git'	
                        sh """
						ls -l
						cd api-bdd-framework/
						touch result.txt
						mvn clean install > result.txt
						ls -l
						"""
						}	
					}
				}	
			}
		}
		post {
			always {
				script{		
						emailext attachmentsPattern: "api-bdd-framework/result.txt", 
                        to: "engg-enablement-pune@tsys.com",
                        subject: "Please find the logs attached - '${env.JOB_NAME}'",
                        body: "Please find more details ${env.JOB_URL} "
					}
			}
	}
}
