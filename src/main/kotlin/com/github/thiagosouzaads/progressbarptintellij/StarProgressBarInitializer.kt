package com.github.thiagosouzaads.progressbarptintellij

import com.intellij.ide.AppLifecycleListener
import java.awt.AWTEvent
import java.awt.Component
import java.awt.Container
import java.awt.Toolkit
import java.awt.Window
import java.awt.event.ContainerEvent
import javax.swing.JProgressBar
import javax.swing.SwingUtilities
import javax.swing.UIManager

class StarProgressBarInitializer : AppLifecycleListener {

    private val hookKey = "redStarUiHook"

    override fun appFrameCreated(commandLineArgs: List<String>) {
        val factory = RedStarProgressBarUIFactory::class.java
        UIManager.put("ProgressBarUI", factory.name)
        UIManager.getDefaults()[factory.name] = factory

        Toolkit.getDefaultToolkit().addAWTEventListener({ event ->
            if (event is ContainerEvent && event.id == ContainerEvent.COMPONENT_ADDED) {
                applyToTree(event.child)
            }
        }, AWTEvent.CONTAINER_EVENT_MASK)

        SwingUtilities.invokeLater {
            for (window in Window.getWindows()) applyToTree(window)
        }
    }

    private fun applyToTree(component: Component?) {
        if (component == null) return
        if (component is JProgressBar) installCustomUI(component)
        if (component is Container) {
            for (child in component.components) applyToTree(child)
        }
    }

    private fun installCustomUI(pb: JProgressBar) {
        SwingUtilities.invokeLater {
            if (pb.ui !is RedStarProgressBarUI) {
                pb.setUI(RedStarProgressBarUI())
            }
            if (pb.getClientProperty(hookKey) == null) {
                pb.putClientProperty(hookKey, true)
                pb.addPropertyChangeListener("UI") { evt ->
                    if (evt.newValue !is RedStarProgressBarUI) {
                        SwingUtilities.invokeLater {
                            if (pb.ui !is RedStarProgressBarUI) {
                                pb.setUI(RedStarProgressBarUI())
                            }
                        }
                    }
                }
            }
        }
    }
}
