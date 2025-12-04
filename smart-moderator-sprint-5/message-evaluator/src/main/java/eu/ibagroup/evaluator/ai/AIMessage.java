/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.ai;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Utility class containing predefined message templates and role constants.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AIMessage {

    public static final String SYSTEM_MSG = """
            You are a strict classifier. Reply exactly with ACCEPTED or REJECTED and nothing else.
            """;

    public static final String SYSTEM_ROLE = "system";

    public static final String USER_MSG = """
            RULE:
            %s
            
            TEXT:
            "%s"
            
            TASK:
            Decide whether the TEXT complies with the RULE. Output exactly ACCEPTED or REJECTED.
            """;

    public static final String USER_MSG_TEMPLATE = """
            RULE:
            "{rule}"
            
            TEXT:
            "{text}"
            
            TASK:
            Decide whether the TEXT complies with the RULE. Output exactly ACCEPTED or REJECTED.
            """;

    public static final String USER_ROLE = "user";

}
