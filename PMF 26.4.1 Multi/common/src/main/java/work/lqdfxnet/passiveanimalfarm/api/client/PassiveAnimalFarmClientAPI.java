package work.lqdfxnet.passiveanimalfarm.api.client;

import java.lang.reflect.InvocationTargetException;

public class PassiveAnimalFarmClientAPI {

    private static final InternalClientMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalClientMethods) Class.forName("work.lqdfxnet.passiveanimalfarm.client.InternalClientMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
