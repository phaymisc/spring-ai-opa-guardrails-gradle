package piipolicy

import rego.v1

default allow := false

# Allow the prompt only if it does NOT contain sensitive keywords or SSN patterns
allow if {
    not contains_sensitive_data
}

contains_sensitive_data if {
    some word in ["password", "secret", "api_key", "ssn"]
    print("***** OPA FULL INPUT:", input)
    print("******INPUT.userPrompt VALUE:", object.get(input, "userPrompt", "MISSING_PROMPT_KEY"))

    contains(lower(input.userPrompt), word)
}

contains_sensitive_data if {
    regex.match(`\b\d{3}-\d{2}-\d{4}\b`, input.userPrompt)
}
