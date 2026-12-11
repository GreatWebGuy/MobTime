package com.greatwebguy.application;

import java.util.Arrays;
import java.util.stream.Collectors;
import org.approvaltests.Approvals;
import org.junit.jupiter.api.Test;

public class RotationTest {

    @Test
    public void rotationSkipsBreaks() {
        Approvals.verify(rotate("Ann", "Bob", "break", "Cat"));
    }

    @Test
    public void twoPeople() {
        Approvals.verify(rotate("Ann", "Bob"));
    }

    @Test
    public void onePerson() {
        Approvals.verify(rotate("Ann"));
    }

    @Test
    public void consecutiveBreaks() {
        Approvals.verify(rotate("Ann", "break", "break", "Bob"));
    }

    @Test
    public void onlyBreaks() {
        Approvals.verify(rotate("break", "break"));
    }

    @Test
    public void noUsers() {
        Approvals.verify(rotate());
    }

    private static String rotate(String... names) {
        Settings settings = Settings.instance();
        settings.users.setAll(Arrays.stream(names).map(People::new).collect(Collectors.toList()));
        StringBuilder out = new StringBuilder("users: " + String.join(", ", names) + "\n\n");
        int turns = Math.max(names.length, 1);
        for (int i = 0; i < turns; i++) {
            settings.setCurrentUser(i);
            out.append(String.format(
                    "[%s] [%s] [%s] (mini: %s)%n",
                    settings.userMessage.get(),
                    settings.talkerMessage.get(),
                    settings.upNextMessage.get(),
                    settings.userName.get()));
        }
        return out.toString();
    }
}
