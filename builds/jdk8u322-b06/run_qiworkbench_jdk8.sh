#!/bin/bash

# NOTE: tomcat must be started using jdk8 also. This requires tomcat.conf::CATALINA_OPTS to not
# include all the --add-opens

/usr/java/jdk8u322-b06/bin/java -Xbootclasspath/a:/opt/OpenWebStart/openwebstart.jar -Dicedtea-web.bin.location=/opt/OpenWebStart/javaws -Xmx1024m -Xincgc net.sourceforge.jnlp.runtime.Boot -Xnofork qiw_httpinvoker.jnlp

