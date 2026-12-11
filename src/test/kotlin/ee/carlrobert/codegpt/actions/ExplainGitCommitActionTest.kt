package ee.carlrobert.codegpt.actions

import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.components.service
import com.intellij.openapi.vcs.VcsDataKeys
import com.intellij.testFramework.PlatformTestUtil
import ee.carlrobert.codegpt.toolwindow.chat.ChatToolWindowContentManager
import ee.carlrobert.codegpt.ui.textarea.header.tag.GitCommitTagDetails
import git4idea.GitRevisionNumber
import git4idea.commands.GitCommand
import org.assertj.core.api.Assertions.assertThat
import testsupport.VcsTestCase

class ExplainGitCommitActionTest : VcsTestCase() {

    fun testActionIsDisabledWithoutSelectedCommits() {
        val action = ExplainGitCommitAction()
        val event = createEvent()

        action.update(event)

        assertThat(event.presentation.isEnabled).isFalse()
    }

    fun testAttachesSelectedCommitWhenNoChatTabIsOpen() {
        git(GitCommand.INIT)
        git(GitCommand.CONFIG, listOf("user.name", "ProxyAI Test"))
        git(GitCommand.CONFIG, listOf("user.email", "proxyai@example.invalid"))
        git(GitCommand.CONFIG, listOf("commit.gpgsign", "false"))
        git(GitCommand.COMMIT, listOf("--allow-empty", "-m", "Initial commit"))
        val hash = requireNotNull(registerRepository().currentRevision)
        val manager = project.service<ChatToolWindowContentManager>()
        assertThat(manager.tryFindActiveChatTabPanel()).isEmpty()

        val action = ExplainGitCommitAction()
        val event = createEvent(hash)
        action.update(event)
        assertThat(event.presentation.isEnabled).isTrue()
        action.actionPerformed(event)

        PlatformTestUtil.waitWithEventsDispatching(
            "The selected commit was not attached to a new Chat tab",
            {
                manager.tryFindActiveChatTabPanel()
                    .map { panel -> panel.selectedTags.filterIsInstance<GitCommitTagDetails>().any { it.commitHash == hash } }
                    .orElse(false)
            },
            5
        )
    }

    private fun createEvent(hash: String? = null): AnActionEvent {
        val context = SimpleDataContext.builder().add(CommonDataKeys.PROJECT, project)
        if (hash != null) {
            context.add(VcsDataKeys.VCS_REVISION_NUMBERS, arrayOf(GitRevisionNumber(hash)))
        }
        return AnActionEvent.createEvent(context.build(), null, ActionPlaces.UNKNOWN, ActionUiKind.NONE, null)
    }
}
