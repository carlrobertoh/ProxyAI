package ee.carlrobert.codegpt.agent.clients

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class CodeCompletionSupportTest {

    @Test
    fun `should ignore null message content and use delta content`() {
        val payload = """{"choices":[{"message":{"content":null},"delta":{"content":"return 42"}}]}"""

        assertThat(parseOpenAIChatCompletion(payload)).isEqualTo("return 42")
    }

    @Test
    fun `should return no completion when message and delta content are null`() {
        val payload = """{"choices":[{"message":{"content":null},"delta":{"content":null}}]}"""

        assertThat(parseOpenAIChatCompletion(payload)).isEmpty()
    }

    @Test
    fun `should return no completion when only null delta content is present`() {
        val payload = """{"choices":[{"delta":{"content":null}}]}"""

        assertThat(parseOpenAIChatCompletion(payload)).isEmpty()
    }

    @Test
    fun `should preserve null when returned as text`() {
        val payload = """{"choices":[{"message":{"content":"null"},"delta":{"content":"ignored"}}]}"""

        assertThat(parseOpenAIChatCompletion(payload)).isEqualTo("null")
    }
}
