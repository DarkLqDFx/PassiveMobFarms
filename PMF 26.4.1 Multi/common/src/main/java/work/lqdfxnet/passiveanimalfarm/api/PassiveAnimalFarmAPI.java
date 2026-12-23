package work.lqdfxnet.passiveanimalfarm.api;

import java.lang.reflect.InvocationTargetException;

public class PassiveAnimalFarmAPI {

    public static final String MOD_ID = "passiveanimalfarm";

    private static final InternalMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalMethods) Class.forName("work.lqdfxnet.passiveanimalfarm.InternalMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
