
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
						cat result.txt
						"""
						}	
					}
				}	
			}
		}
	post { 
       always { 
          script{
          		mailRecipients =  'shubhamthakral@tsys.com;ydesai@tsys.com;grevanwar@tsys.com'
				jobName =  currentBuild.fullDisplayName
			    status = currentBuild.currentResult
			    params = currentBuild.buildVariables
			    sh "echo ${status}"
			    sh "echo ${params}"
			  
			emailext attachmentsPattern: "api-bdd-framework/result.txt",   
			to: "${mailRecipients}",
			subject: "[Jenkins] POST Build status : ${status} :: ${jobName} ",
		  	body: "Please find more details ${env.JOB_URL} "
	  }
	  cleanWs()
        }
    }
}
