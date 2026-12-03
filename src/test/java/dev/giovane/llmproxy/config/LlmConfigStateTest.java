package dev.giovane.llmproxy.config;

import dev.giovane.llmproxy.router.Router;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LlmConfigStateTest {

    private static final ProxyProperties.Upstream BASE =
            new ProxyProperties.Upstream("https://openrouter.ai/api", "env-key", "env-model", null);

    @Test
    void effectiveReturnsBaseUnchangedWhenNoOverrideIsSet() {
        LlmConfigState state = new LlmConfigState();

        ProxyProperties.Upstream result = state.effective(Router.OPENROUTER, BASE);

        assertThat(result).isSameAs(BASE);
    }

    @Test
    void effectiveReturnsOverriddenValuesWhenSet() {
        LlmConfigState state = new LlmConfigState();
        state.setOpenrouterApiKey("override-key");
        state.setOpenrouterDefaultModel("override-model");

        ProxyProperties.Upstream result = state.effective(Router.OPENROUTER, BASE);

        assertThat(result.apiKey()).isEqualTo("override-key");
        assertThat(result.defaultModel()).isEqualTo("override-model");
        assertThat(result.baseUrl()).isEqualTo(BASE.baseUrl());
    }

    @Test
    void overridePreservesOpenrouterToggles() {
        var base = new ProxyProperties.Upstream("https://openrouter.ai/api", "env-key", "env-model", null,
                false, false, true);
        LlmConfigState state = new LlmConfigState();
        state.setOpenrouterApiKey("override-key");

        ProxyProperties.Upstream result = state.effective(Router.OPENROUTER, base);

        assertThat(result.apiKey()).isEqualTo("override-key");
        assertThat(result.usageAccounting()).isFalse();
        assertThat(result.promptCache()).isFalse();
        assertThat(result.reasoningDefaultOff()).isTrue();
    }

    @Test
    void settingEmptyStringClearsOverrideAndFallsBackToBase() {
        LlmConfigState state = new LlmConfigState();
        state.setOpenrouterApiKey("override-key");

        state.setOpenrouterApiKey("");

        ProxyProperties.Upstream result = state.effective(Router.OPENROUTER, BASE);
        assertThat(result.apiKey()).isEqualTo(BASE.apiKey());
    }

    @Test
    void llamaCppOverridesDoNotAffectOpenrouterTarget() {
        LlmConfigState state = new LlmConfigState();
        state.setLlamaCppDefaultModel("local-override");

        ProxyProperties.Upstream result = state.effective(Router.OPENROUTER, BASE);

        assertThat(result).isSameAs(BASE);
    }

    @Test
    void overrideEqualToBaseInDifferentInstanceReturnsBase() {
        LlmConfigState state = new LlmConfigState();
        state.setOpenrouterApiKey(new String("env-key"));
        state.setOpenrouterDefaultModel(new String("env-model"));

        assertThat(state.effective(Router.OPENROUTER, BASE)).isSameAs(BASE);
    }
}
