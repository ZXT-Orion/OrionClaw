package com.orion.orionclaw.accessibility

import android.view.accessibility.AccessibilityNodeInfo

/**
 * Builds text representations of the UI tree from AccessibilityNodeInfo.
 *
 * This is the equivalent of `adb shell uiautomator dump` but runs in-process
 * via Accessibility Service — same data source, no root/ADB needed.
 *
 * Two output modes:
 * 1. snapshot: Playwright-style with [ref] IDs for interactive elements
 * 2. readScreen: Pure text extraction — all visible text on screen, structured
 */
class SnapshotBuilder {

    data class ElementRef(
        val ref: String,
        val node: AccessibilityNodeInfo,
        val bounds: android.graphics.Rect
    )

    private val refs = mutableListOf<ElementRef>()
    private var refCounter = 0

    /**
     * Playwright-mode snapshot.
     * Returns UI tree with [e1], [e2] refs for every meaningful element.
     * AI uses refs to perform tap/type/swipe actions.
     */
    fun build(root: AccessibilityNodeInfo?): Pair<String, List<ElementRef>> {
        refs.clear()
        refCounter = 0

        if (root == null) return Pair("(empty screen)", emptyList())

        val sb = StringBuilder()
        traverseForSnapshot(root, sb, depth = 0)
        return Pair(sb.toString(), refs.toList())
    }

    /**
     * Read screen — extract all visible text content as structured text.
     * Similar to `adb shell uiautomator dump` but output as readable text, not XML.
     * Captures everything: labels, buttons, inputs, content descriptions, etc.
     */
    fun readScreen(root: AccessibilityNodeInfo?): String {
        if (root == null) return "(empty screen)"

        val sb = StringBuilder()
        val packageName = root.packageName?.toString() ?: "unknown"
        sb.appendLine("=== Screen Content ===")
        sb.appendLine("App: $packageName")
        sb.appendLine()

        traverseForRead(root, sb, depth = 0)
        return sb.toString()
    }

    /**
     * Get just the flat text — all visible text on screen as a single block.
     * Useful for quick content extraction without structure.
     */
    fun extractText(root: AccessibilityNodeInfo?): String {
        if (root == null) return ""
        val texts = mutableListOf<String>()
        collectTexts(root, texts)
        return texts.joinToString("\n")
    }

    // === Snapshot mode traversal ===

    private fun traverseForSnapshot(node: AccessibilityNodeInfo, sb: StringBuilder, depth: Int) {
        val indent = "  ".repeat(depth)
        val className = node.className?.toString()?.substringAfterLast('.') ?: "Unknown"
        val text = node.text?.toString()
        val contentDesc = node.contentDescription?.toString()
        val isClickable = node.isClickable
        val isEditable = node.isEditable
        val isScrollable = node.isScrollable
        @Suppress("DEPRECATION")
        val isChecked = node.isChecked
        val isCheckable = node.isCheckable
        val isSelected = node.isSelected
        val viewId = node.viewIdResourceName?.substringAfterLast('/')

        val hasContent = text != null || contentDesc != null
        val isInteractive = isClickable || isEditable || isScrollable
        val shouldRef = hasContent || isInteractive

        if (shouldRef) {
            val ref = "e${++refCounter}"
            val bounds = android.graphics.Rect()
            node.getBoundsInScreen(bounds)
            refs.add(ElementRef(ref, node, bounds))

            sb.append("$indent[$ref] $className")
            if (text != null) sb.append(" \"$text\"")
            if (contentDesc != null && contentDesc != text) sb.append(" ($contentDesc)")

            val attrs = mutableListOf<String>()
            if (isClickable) attrs.add("clickable")
            if (isEditable) attrs.add("editable")
            if (isScrollable) attrs.add("scrollable")
            if (isCheckable) attrs.add(if (isChecked) "checked" else "unchecked")
            if (isSelected) attrs.add("selected")
            if (viewId != null) attrs.add("id:$viewId")
            if (attrs.isNotEmpty()) sb.append(" {${attrs.joinToString(", ")}}")
            sb.appendLine()
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverseForSnapshot(child, sb, depth + if (shouldRef) 1 else 0)
        }
    }

    // === Read screen mode traversal ===

    private fun traverseForRead(node: AccessibilityNodeInfo, sb: StringBuilder, depth: Int) {
        val indent = "  ".repeat(depth)
        val className = node.className?.toString()?.substringAfterLast('.') ?: ""
        val text = node.text?.toString()
        val contentDesc = node.contentDescription?.toString()
        val isEditable = node.isEditable
        val isCheckable = node.isCheckable
        @Suppress("DEPRECATION")
        val isChecked = node.isChecked

        // Build a human-readable line
        val parts = mutableListOf<String>()

        when {
            isEditable && text != null -> parts.add("[Input: \"$text\"]")
            isEditable -> parts.add("[Input: (empty)]")
            isCheckable -> parts.add("[${if (isChecked) "x" else " "}] ${text ?: contentDesc ?: ""}")
            className == "Button" && text != null -> parts.add("[Button: $text]")
            text != null -> parts.add(text)
            contentDesc != null -> parts.add("($contentDesc)")
        }

        if (parts.isNotEmpty()) {
            sb.appendLine("$indent${parts.joinToString(" ")}")
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverseForRead(child, sb, depth + if (parts.isNotEmpty()) 1 else 0)
        }
    }

    // === Flat text extraction ===

    private fun collectTexts(node: AccessibilityNodeInfo, texts: MutableList<String>) {
        node.text?.toString()?.let { if (it.isNotBlank()) texts.add(it) }
        node.contentDescription?.toString()?.let { desc ->
            if (desc.isNotBlank() && desc != node.text?.toString()) texts.add(desc)
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectTexts(child, texts)
        }
    }
}
