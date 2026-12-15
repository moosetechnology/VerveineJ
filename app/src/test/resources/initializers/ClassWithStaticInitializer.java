package initializers;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * This example creates Initializers with no parent types (among other things), for now at least.
 */
public abstract class ClassWithStaticInitializer {
    protected static final Map<String, Integer> NUMBER_TYPES = Collections.unmodifiableMap(
            new HashMap<String, Integer>() {

                {
                    put("byte", 0);
                }
            });

    protected static final Map<String, Integer> NUMBER_OPS = Collections.unmodifiableMap(
            new HashMap<String, Integer>() {

                {
                    put("plus", 0);
                }
            });

    
}

