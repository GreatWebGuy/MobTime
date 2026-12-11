package com.greatwebguy.application;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.approvaltests.Approvals;
import org.junit.jupiter.api.Test;

/** The CLI and the MCP server are both generated from the registry, so these are the two views of it. */
public class CommandRegistryTest {

    @Test
    public void cliHelp() {
        Approvals.verify(Commands.cliHelp());
    }

    @Test
    public void mcpToolList() {
        Approvals.verify(Commands.mcpToolList());
    }

    @Test
    public void everyCommandIsOfferedByBothTheCliAndMcp() {
        for (Command command : Commands.all()) {
            assertTrue(
                    Commands.cliHelp().contains("  " + command.usage() + "\n"), command.name() + " is missing in CLI");
            assertTrue(
                    Commands.mcpToolList().contains("{\"name\":\"" + command.name() + "\""),
                    command.name() + " is missing in MCP");
        }
    }
}
