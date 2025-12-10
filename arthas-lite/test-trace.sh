#!/bin/bash
echo "=== Arthas Lite Trace Demo ==="
echo "1. First, start the MathGame program in another terminal:"
echo "   cd arthas-lite"
echo "   ./run.sh"
echo
echo "2. Find the PID of the MathGame process:"
echo "   jps | grep MathGame"
echo
echo "3. Attach and trace the primeFactors method:"
echo "   java --add-opens java.base/java.lang=ALL-UNNAMED \
        --add-opens java.base/java.lang.reflect=ALL-UNNAMED \
        --add-opens java.base/java.security=ALL-UNNAMED \
        -jar target/arthas-lite-3.7.0.jar trace com.alibaba.arthas.lite.test.MathGame primeFactors"
echo
echo "4. Or trace all methods:"
echo "   java --add-opens java.base/java.lang=ALL-UNNAMED \
        --add-opens java.base/java.lang.reflect=ALL-UNNAMED \
        --add-opens java.base/java.security=ALL-UNNAMED \
        -jar target/arthas-lite-3.7.0.jar trace com.alibaba.arthas.lite.test.MathGame *"
echo
echo "5. To show thread stacks:"
echo "   java -jar target/arthas-lite-3.7.0.jar thread"