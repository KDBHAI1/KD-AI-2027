package com.kdai.assistant.commands

/** What commands 91-100 can do to the background assistant. */
interface AssistantControl {
    fun startBackground(): Reply
    fun stopBackground(): Reply
    fun setWake(on: Boolean): Reply
    fun setContinuous(on: Boolean): Reply
    fun sleep(): Reply
    fun repeatLast(): Reply
}
