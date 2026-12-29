package com.kdai.assistant.commands

/** The command table. Ids 91-100 control the assistant itself. */
private fun t(s: String): List<String> = s.split("|")

val COMMANDS: List<Cmd> = listOf(
    Cmd(
        1, Cat.PHONE, "Flashlight on",
        t(
            "flashlight on|torch on|turn on flashlight|turn on torch|torch chalu|torch chalu karo|" +
            "\u0a9f\u0acb\u0ab0\u0acd\u0a9a \u0a9a\u0abe\u0ab2\u0ac1|\u0a9f\u0acb\u0ab0\u0acd\u0a9a \u0a9a\u0abe" +
            "\u0ab2\u0ac1 \u0a95\u0ab0\u0acb|\u091f\u0949\u0930\u094d\u091a \u091a\u093e\u0932\u0942|" +
            "\u091f\u0949\u0930\u094d\u091a \u0911\u0928|\u092b\u094d\u0932\u0948\u0936\u0932\u093e\u0907\u091f" +
            " \u091a\u093e\u0932\u0942|\u0aab\u0acd\u0ab2\u0ac7\u0ab6\u0ab2\u0abe\u0a87\u0a9f \u0a9a\u0abe\u0ab2" +
            "\u0ac1"
        ), prio = 2
    ),
    Cmd(
        2, Cat.PHONE, "Flashlight off",
        t(
            "flashlight off|torch off|turn off flashlight|turn off torch|torch band|torch band karo|" +
            "\u0a9f\u0acb\u0ab0\u0acd\u0a9a \u0aac\u0a82\u0aa7|\u0a9f\u0acb\u0ab0\u0acd\u0a9a \u0aac\u0a82\u0aa7" +
            " \u0a95\u0ab0\u0acb|\u091f\u0949\u0930\u094d\u091a \u092c\u0902\u0926|\u091f\u0949\u0930\u094d\u091a" +
            " \u0911\u092b|\u092b\u094d\u0932\u0948\u0936\u0932\u093e\u0907\u091f \u092c\u0902\u0926|" +
            "\u0aab\u0acd\u0ab2\u0ac7\u0ab6\u0ab2\u0abe\u0a87\u0a9f \u0aac\u0a82\u0aa7"
        ), prio = 2
    ),
    Cmd(
        3, Cat.PHONE, "Volume up",
        t(
            "volume up|increase volume|louder|volume badhao|awaj vadharo|\u0906\u0935\u093e\u091c \u092c\u0922" +
            "\u093c\u093e\u0913|\u0906\u0935\u093e\u091c\u093c \u092c\u0922\u093c\u093e\u0913|" +
            "\u0935\u0949\u0932\u094d\u092f\u0942\u092e \u092c\u0922\u093c\u093e\u0913|\u0a85\u0ab5\u0abe\u0a9c" +
            " \u0ab5\u0aa7\u0abe\u0ab0\u0acb|\u0ab5\u0acb\u0ab2\u0acd\u0aaf\u0ac1\u0aae \u0ab5\u0aa7\u0abe\u0ab0" +
            "\u0acb"
        ), prio = 2
    ),
    Cmd(
        4, Cat.PHONE, "Volume down",
        t(
            "volume down|decrease volume|lower volume|volume ghatao|awaj ochho karo|\u0906\u0935\u093e\u091c " +
            "\u0915\u092e \u0915\u0930\u094b|\u0906\u0935\u093e\u091c\u093c \u0915\u092e \u0915\u0930\u094b|" +
            "\u0935\u0949\u0932\u094d\u092f\u0942\u092e \u0915\u092e \u0915\u0930\u094b|\u0a85\u0ab5\u0abe\u0a9c" +
            " \u0a98\u0a9f\u0abe\u0aa1\u0acb|\u0ab5\u0acb\u0ab2\u0acd\u0aaf\u0ac1\u0aae \u0a98\u0a9f\u0abe\u0aa1" +
            "\u0acb"
        ), prio = 2
    ),
    Cmd(
        5, Cat.PHONE, "Mute",
        t(
            "mute|silent mode|phone mute|\u092e\u094d\u092f\u0942\u091f|\u092e\u094d\u092f\u0942\u091f \u0915" +
            "\u0930\u094b|\u0aae\u0acd\u0aaf\u0ac2\u0a9f|\u0aae\u0acd\u0aaf\u0ac1\u0a9f|\u0a85\u0ab5\u0abe\u0a9c" +
            " \u0aac\u0a82\u0aa7"
        ), prio = 2
    ),
    Cmd(
        6, Cat.PHONE, "Unmute",
        t(
            "unmute|sound on|awaj chalu|\u0905\u0928\u092e\u094d\u092f\u0942\u091f|\u0906\u0935\u093e\u091c \u091a" +
            "\u093e\u0932\u0942|\u0906\u0935\u093e\u091c\u093c \u091a\u093e\u0932\u0942|\u0a85\u0aa8\u0aae\u0acd" +
            "\u0aaf\u0ac2\u0a9f|\u0a85\u0ab5\u0abe\u0a9c \u0a9a\u0abe\u0ab2\u0ac1"
        ), prio = 2
    ),
    Cmd(
        7, Cat.PHONE, "Maximum volume",
        t(
            "maximum volume|max volume|full volume|volume full|\u092b\u0941\u0932 \u0935\u0949\u0932\u094d\u092f" +
            "\u0942\u092e|\u0935\u0949\u0932\u094d\u092f\u0942\u092e \u092b\u0941\u0932|\u0aab\u0ac1\u0ab2 \u0ab5" +
            "\u0acb\u0ab2\u0acd\u0aaf\u0ac1\u0aae|\u0ab5\u0acb\u0ab2\u0acd\u0aaf\u0ac1\u0aae \u0aab\u0ac1\u0ab2"
        ), prio = 3
    ),
    Cmd(
        8, Cat.PHONE, "Brightness",
        t(
            "brightness|screen brightness|brightness badhao|brightness ghatao|\u092c\u094d\u0930\u093e\u0907\u091f" +
            "\u0928\u0947\u0938|\u0938\u094d\u0915\u094d\u0930\u0940\u0928 \u092c\u094d\u0930\u093e\u0907\u091f" +
            "\u0928\u0947\u0938|\u0aac\u0acd\u0ab0\u0abe\u0a87\u0a9f\u0aa8\u0ac7\u0ab8|\u0ab8\u0acd\u0a95\u0acd" +
            "\u0ab0\u0ac0\u0aa8 \u0aac\u0acd\u0ab0\u0abe\u0a87\u0a9f\u0aa8\u0ac7\u0ab8"
        ), prio = 1
    ),
    Cmd(
        9, Cat.PHONE, "Wi-Fi settings",
        t(
            "wifi|wi-fi|wifi settings|wifi on|wifi off|\u0935\u093e\u0908\u092b\u093e\u0908|" +
            "\u0935\u093e\u0908-\u092b\u093e\u0908|\u0ab5\u0abe\u0a87\u0aab\u0abe\u0a87|\u0ab5\u0abe\u0a88\u0aab" +
            "\u0abe\u0a88"
        ), prio = 1
    ),
    Cmd(
        10, Cat.PHONE, "Bluetooth settings",
        t(
            "bluetooth|bluetooth settings|bluetooth on|bluetooth off|\u092c\u094d\u0932\u0942\u091f\u0942\u0925" +
            "|\u0aac\u0acd\u0ab2\u0ac2\u0a9f\u0ac2\u0aa5|\u0aac\u0acd\u0ab2\u0ac1\u0a9f\u0ac1\u0aa5"
        ), prio = 1
    ),
    Cmd(
        11, Cat.PHONE, "Airplane mode",
        t(
            "airplane mode|flight mode|aeroplane mode|\u090f\u092f\u0930\u092a\u094d\u0932\u0947\u0928 \u092e" +
            "\u094b\u0921|\u092b\u094d\u0932\u093e\u0907\u091f \u092e\u094b\u0921|\u0a8f\u0ab0\u0aaa\u0acd\u0ab2" +
            "\u0ac7\u0aa8 \u0aae\u0acb\u0aa1|\u0aab\u0acd\u0ab2\u0abe\u0a87\u0a9f \u0aae\u0acb\u0aa1"
        ), prio = 1
    ),
    Cmd(
        12, Cat.PHONE, "Do not disturb",
        t(
            "do not disturb|dnd|\u0921\u0942 \u0928\u0949\u091f \u0921\u093f\u0938\u094d\u091f\u0930\u094d\u092c" +
            "|\u0921\u093f\u0938\u094d\u091f\u0930\u094d\u092c \u0928 \u0915\u0930\u0947\u0902|" +
            "\u0aa1\u0ac1 \u0aa8\u0acb\u0a9f \u0aa1\u0abf\u0ab8\u0acd\u0a9f\u0ab0\u0acd\u0aac"
        ), prio = 1
    ),
    Cmd(
        13, Cat.CALLING, "Call a number or contact",
        t(
            "call|dial|call karo|phone karo|\u0915\u0949\u0932|\u0915\u0949\u0932 \u0915\u0930\u094b|" +
            "\u092b\u094b\u0928 \u0915\u0930\u094b|\u0a95\u0acb\u0ab2|\u0a95\u0acb\u0ab2 \u0a95\u0ab0\u0acb|" +
            "\u0aab\u0acb\u0aa8 \u0a95\u0ab0\u0acb"
        ), confirm = true, prio = 1
    ),
    Cmd(
        14, Cat.CALLING, "Find contact",
        t(
            "find contact|search contact|contact search|contact dhundo|\u0915\u0949\u0928\u094d\u091f\u0948\u0915" +
            "\u094d\u091f \u0916\u094b\u091c\u094b|\u0915\u0949\u0928\u094d\u091f\u0948\u0915\u094d\u091f \u0922" +
            "\u0942\u0902\u0922\u094b|\u0ab8\u0a82\u0aaa\u0ab0\u0acd\u0a95 \u0ab6\u0acb\u0aa7\u0acb|" +
            "\u0a95\u0acb\u0aa8\u0acd\u0a9f\u0ac7\u0a95\u0acd\u0a9f \u0ab6\u0acb\u0aa7\u0acb"
        ), prio = 2
    ),
    Cmd(
        15, Cat.CALLING, "Open dialer",
        t(
            "open dialer|dialer|open phone|phone kholo|\u0921\u093e\u092f\u0932\u0930|\u092b\u094b\u0928 \u0916" +
            "\u094b\u0932\u094b|\u0aa1\u0abe\u0aaf\u0ab2\u0ab0|\u0aab\u0acb\u0aa8 \u0a96\u0acb\u0ab2\u0acb"
        )
    ),
    Cmd(
        16, Cat.CALLING, "Open contacts",
        t(
            "open contacts|contacts|contact list|\u0915\u0949\u0928\u094d\u091f\u0948\u0915\u094d\u091f\u094d" +
            "\u0938|\u0938\u0902\u092a\u0930\u094d\u0915|\u0a95\u0acb\u0aa8\u0acd\u0a9f\u0ac7\u0a95\u0acd\u0a9f" +
            "\u0acd\u0ab8|\u0ab8\u0a82\u0aaa\u0ab0\u0acd\u0a95"
        )
    ),
    Cmd(
        17, Cat.CALLING, "Call history",
        t(
            "call log|call history|recent calls|\u0915\u0949\u0932 \u0939\u093f\u0938\u094d\u091f\u094d\u0930" +
            "\u0940|\u0915\u0949\u0932 \u0932\u0949\u0917|\u0a95\u0acb\u0ab2 \u0ab9\u0abf\u0ab8\u0acd\u0a9f\u0acd" +
            "\u0ab0\u0ac0|\u0a95\u0acb\u0ab2 \u0ab2\u0acb\u0a97"
        ), prio = 2
    ),
    Cmd(
        18, Cat.CALLING, "Add contact",
        t(
            "add contact|new contact|save contact|\u0928\u092f\u093e \u0915\u0949\u0928\u094d\u091f\u0948\u0915" +
            "\u094d\u091f|\u0915\u0949\u0928\u094d\u091f\u0948\u0915\u094d\u091f \u091c\u094b\u0921\u093c\u094b" +
            "|\u0aa8\u0ab5\u0acb \u0a95\u0acb\u0aa8\u0acd\u0a9f\u0ac7\u0a95\u0acd\u0a9f|\u0a95\u0acb\u0aa8\u0acd" +
            "\u0a9f\u0ac7\u0a95\u0acd\u0a9f \u0a89\u0aae\u0ac7\u0ab0\u0acb"
        ), prio = 2
    ),
    Cmd(
        19, Cat.CALLING, "Missed calls",
        t(
            "missed calls|missed call|\u092e\u093f\u0938\u094d\u0921 \u0915\u0949\u0932|\u0aae\u0abf\u0ab8\u0acd" +
            "\u0aa1 \u0a95\u0acb\u0ab2"
        ), prio = 2
    ),
    Cmd(
        20, Cat.CALLING, "Emergency call",
        t(
            "emergency|emergency call|call emergency|\u0907\u092e\u0930\u091c\u0947\u0902\u0938\u0940|" +
            "\u0a87\u0aae\u0ab0\u0a9c\u0aa8\u0acd\u0ab8\u0ac0|\u0a88\u0aae\u0ab0\u0a9c\u0aa8\u0acd\u0ab8\u0ac0"
        ), confirm = true, prio = 2
    ),
    Cmd(
        21, Cat.MESSAGING, "Open WhatsApp",
        t(
            "open whatsapp|whatsapp|whatsapp kholo|\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u090f\u092a|" +
            "\u0935\u0949\u091f\u094d\u0938\u0910\u092a|\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u0910\u092a" +
            "|\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a8f\u0aaa|\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a85\u0aaa"
        )
    ),
    Cmd(
        22, Cat.MESSAGING, "WhatsApp message",
        t(
            "whatsapp message|send whatsapp|whatsapp to|whatsapp par message|\u0935\u094d\u0939\u093e\u091f\u094d" +
            "\u0938\u090f\u092a \u092e\u0948\u0938\u0947\u091c|\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u090f" +
            "\u092a \u092a\u0930 \u092e\u0948\u0938\u0947\u091c|\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a8f\u0aaa \u0aae" +
            "\u0ac7\u0ab8\u0ac7\u0a9c|\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a8f\u0aaa \u0aaa\u0ab0 \u0aae\u0ac7\u0ab8" +
            "\u0ac7\u0a9c"
        ), confirm = true, prio = 2
    ),
    Cmd(
        23, Cat.MESSAGING, "Open WhatsApp Business",
        t(
            "whatsapp business|\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u090f\u092a \u092c\u093f\u091c\u093c" +
            "\u0928\u0947\u0938|\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a8f\u0aaa \u0aac\u0abf\u0a9d\u0aa8\u0ac7\u0ab8"
        ), prio = 2
    ),
    Cmd(
        24, Cat.MESSAGING, "Send SMS",
        t(
            "send sms|sms|text message|send message|sms karo|message karo|\u090f\u0938\u090f\u092e\u090f\u0938" +
            "|\u092e\u0948\u0938\u0947\u091c \u092d\u0947\u091c\u094b|\u0a8f\u0ab8\u0a8f\u0aae\u0a8f\u0ab8|" +
            "\u0aae\u0ac7\u0ab8\u0ac7\u0a9c \u0aae\u0acb\u0a95\u0ab2\u0acb"
        ), confirm = true, prio = 1
    ),
    Cmd(
        25, Cat.MESSAGING, "Open Messages",
        t(
            "open messages|messages app|inbox|\u092e\u0948\u0938\u0947\u091c \u0916\u094b\u0932\u094b|" +
            "\u0aae\u0ac7\u0ab8\u0ac7\u0a9c \u0a96\u0acb\u0ab2\u0acb|sms kholo"
        ), prio = 2
    ),
    Cmd(
        26, Cat.MESSAGING, "Open Telegram",
        t(
            "telegram|\u091f\u0947\u0932\u0940\u0917\u094d\u0930\u093e\u092e|\u0a9f\u0ac7\u0ab2\u0abf\u0a97\u0acd" +
            "\u0ab0\u0abe\u0aae"
        )
    ),
    Cmd(
        27, Cat.MESSAGING, "Open Gmail",
        t(
            "gmail|\u091c\u0940\u092e\u0947\u0932|\u0a9c\u0ac0\u0aae\u0ac7\u0ab2|open mail|" +
            "check mail|check email"
        )
    ),
    Cmd(
        28, Cat.MESSAGING, "Send email",
        t(
            "send email|compose email|write email|email to|\u0908\u092e\u0947\u0932 \u092d\u0947\u091c\u094b|" +
            "\u0908\u092e\u0947\u0932 \u0932\u093f\u0916\u094b|\u0a88\u0aae\u0ac7\u0ab2 \u0aae\u0acb\u0a95\u0ab2" +
            "\u0acb|\u0a87\u0aae\u0ac7\u0a87\u0ab2 \u0aae\u0acb\u0a95\u0ab2\u0acb"
        ), confirm = true, prio = 2
    ),
    Cmd(
        29, Cat.CAMERA, "Open camera",
        t(
            "open camera|camera|camera kholo|\u0915\u0948\u092e\u0930\u093e|\u0915\u0948\u092e\u0930\u093e \u0916" +
            "\u094b\u0932\u094b|\u0a95\u0ac7\u0aae\u0ac7\u0ab0\u0abe|\u0a95\u0ac7\u0aae\u0ac7\u0ab0\u0abe \u0a96" +
            "\u0acb\u0ab2\u0acb"
        )
    ),
    Cmd(
        30, Cat.CAMERA, "Take photo",
        t(
            "take photo|take a photo|take picture|click photo|photo kheencho|\u092b\u094b\u091f\u094b \u0932\u094b" +
            "|\u092b\u094b\u091f\u094b \u0916\u0940\u0902\u091a\u094b|\u0aab\u0acb\u0a9f\u0acb \u0aaa\u0abe\u0aa1" +
            "\u0acb|\u0aab\u0acb\u0a9f\u0acb \u0ab2\u0acb"
        ), prio = 2
    ),
    Cmd(
        31, Cat.CAMERA, "Record video",
        t(
            "record video|video record|take video|\u0935\u0940\u0921\u093f\u092f\u094b \u0930\u093f\u0915\u0949" +
            "\u0930\u094d\u0921|\u0ab5\u0abf\u0aa1\u0abf\u0aaf\u0acb \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1" +
            "|\u0ab5\u0abf\u0aa1\u0ac0\u0aaf\u0acb \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1"
        ), prio = 2
    ),
    Cmd(
        32, Cat.CAMERA, "Selfie",
        t(
            "selfie|front camera|\u0938\u0947\u0932\u094d\u092b\u0940|\u0938\u0947\u0932\u094d\u092b\u0940 \u0932" +
            "\u094b|\u0ab8\u0ac7\u0ab2\u0acd\u0aab\u0ac0"
        ), prio = 2
    ),
    Cmd(
        33, Cat.CAMERA, "Open gallery",
        t(
            "open gallery|gallery|photos kholo|\u0917\u0948\u0932\u0930\u0940|\u0917\u0948\u0932\u0930\u0940 " +
            "\u0916\u094b\u0932\u094b|\u0a97\u0ac7\u0ab2\u0ac7\u0ab0\u0ac0|\u0a97\u0ac7\u0ab2\u0ac7\u0ab0\u0ac0" +
            " \u0a96\u0acb\u0ab2\u0acb"
        )
    ),
    Cmd(
        34, Cat.CAMERA, "Google Photos",
        t(
            "google photos|\u0a97\u0ac2\u0a97\u0ab2 \u0aab\u0acb\u0a9f\u0acb\u0a9d|\u0917\u0942\u0917\u0932 \u092b" +
            "\u094b\u091f\u094b\u091c"
        ), prio = 2
    ),
    Cmd(
        35, Cat.MEDIA, "Play music",
        t(
            "play music|resume music|music chalu|gaana chalu|\u092e\u094d\u092f\u0942\u091c\u093f\u0915 \u091a" +
            "\u0932\u093e\u0913|\u0917\u093e\u0928\u093e \u091a\u0932\u093e\u0913|\u0938\u0902\u0917\u0940\u0924" +
            " \u091a\u0932\u093e\u0913|\u0aae\u0acd\u0aaf\u0ac1\u0a9d\u0abf\u0a95 \u0a9a\u0ab2\u0abe\u0ab5\u0acb" +
            "|\u0a97\u0ac0\u0aa4 \u0a9a\u0ab2\u0abe\u0ab5\u0acb"
        ), prio = 2
    ),
    Cmd(
        36, Cat.MEDIA, "Pause music",
        t(
            "pause music|pause|music pause|music roko|\u092e\u094d\u092f\u0942\u091c\u093f\u0915 \u0930\u094b" +
            "\u0915\u094b|\u0917\u093e\u0928\u093e \u0930\u094b\u0915\u094b|\u092a\u0949\u091c\u093c|" +
            "\u0aaa\u0acb\u0a9d|\u0a97\u0ac0\u0aa4 \u0aac\u0a82\u0aa7 \u0a95\u0ab0\u0acb"
        ), prio = 2
    ),
    Cmd(
        37, Cat.MEDIA, "Next song",
        t(
            "next song|next track|next|agla gaana|\u0905\u0917\u0932\u093e \u0917\u093e\u0928\u093e|" +
            "\u0905\u0917\u0932\u093e|\u0a86\u0a97\u0ab3\u0aa8\u0ac1\u0a82 \u0a97\u0ac0\u0aa4|" +
            "\u0aaa\u0a9b\u0ac0\u0aa8\u0ac1\u0a82 \u0a97\u0ac0\u0aa4"
        ), prio = 2
    ),
    Cmd(
        38, Cat.MEDIA, "Previous song",
        t(
            "previous song|previous track|previous|pichla gaana|\u092a\u093f\u091b\u0932\u093e \u0917\u093e\u0928" +
            "\u093e|\u092a\u093f\u091b\u0932\u093e|\u0aaa\u0abe\u0a9b\u0ab2\u0ac1\u0a82 \u0a97\u0ac0\u0aa4"
        ), prio = 2
    ),
    Cmd(
        39, Cat.MEDIA, "Stop music",
        t(
            "stop music|music stop|music band karo|\u092e\u094d\u092f\u0942\u091c\u093f\u0915 \u092c\u0902\u0926" +
            " \u0915\u0930\u094b|\u0917\u093e\u0928\u093e \u092c\u0902\u0926 \u0915\u0930\u094b|" +
            "\u0aae\u0acd\u0aaf\u0ac1\u0a9d\u0abf\u0a95 \u0aac\u0a82\u0aa7"
        ), prio = 2
    ),
    Cmd(
        40, Cat.MEDIA, "Open Spotify",
        t(
            "spotify|\u0938\u094d\u092a\u0949\u091f\u093f\u092b\u093e\u0908|\u0ab8\u0acd\u0aaa\u0acb\u0a9f\u0abf" +
            "\u0aab\u0abe\u0a87"
        )
    ),
    Cmd(
        41, Cat.MEDIA, "Open YouTube Music",
        t(
            "youtube music|\u092f\u0942\u091f\u094d\u092f\u0942\u092c \u092e\u094d\u092f\u0942\u091c\u093f\u0915" +
            "|\u0aaf\u0ac1\u0a9f\u0acd\u0aaf\u0ac1\u0aac \u0aae\u0acd\u0aaf\u0ac1\u0a9d\u0abf\u0a95"
        ), prio = 2
    ),
    Cmd(
        42, Cat.MEDIA, "Play on YouTube",
        t(
            "play|play song|song chalao|\u091a\u0932\u093e\u0913|\u0917\u093e\u0928\u093e \u0938\u0941\u0928\u093e" +
            "\u0913|\u0a97\u0ac0\u0aa4 \u0ab8\u0a82\u0aad\u0ab3\u0abe\u0ab5\u0acb|\u0a9a\u0ab2\u0abe\u0ab5\u0acb"
        ), prio = 1
    ),
    Cmd(
        43, Cat.MEDIA, "Open YouTube",
        t(
            "open youtube|youtube|youtube kholo|\u092f\u0942\u091f\u094d\u092f\u0942\u092c|" +
            "\u092f\u0942\u091f\u094d\u092f\u0942\u092c \u0916\u094b\u0932\u094b|\u0aaf\u0ac1\u0a9f\u0acd\u0aaf" +
            "\u0ac1\u0aac|\u0aaf\u0ac1\u0a9f\u0acd\u0aaf\u0ac1\u0aac \u0a96\u0acb\u0ab2\u0acb|" +
            "\u0aaf\u0ac2\u0a9f\u0acd\u0aaf\u0ac1\u0aac"
        )
    ),
    Cmd(
        44, Cat.MEDIA, "Open JioSaavn",
        t(
            "jiosaavn|saavn|\u091c\u093f\u092f\u094b\u0938\u093e\u0935\u0928|\u0a9c\u0abf\u0aaf\u0acb\u0ab8\u0abe" +
            "\u0ab5\u0aa8"
        )
    ),
    Cmd(
        45, Cat.INTERNET, "Google search",
        t(
            "search|google|search for|google search|\u0938\u0930\u094d\u091a|\u0916\u094b\u091c\u094b|" +
            "\u0922\u0942\u0902\u0922\u094b|\u0938\u0930\u094d\u091a \u0915\u0930\u094b|\u0ab8\u0ab0\u0acd\u0a9a" +
            "|\u0ab6\u0acb\u0aa7\u0acb|\u0ab8\u0ab0\u0acd\u0a9a \u0a95\u0ab0\u0acb"
        ), prio = 1
    ),
    Cmd(
        46, Cat.INTERNET, "Open Chrome",
        t(
            "chrome|open chrome|browser|\u0915\u094d\u0930\u094b\u092e|\u092c\u094d\u0930\u093e\u0909\u091c\u093c" +
            "\u0930|\u0a95\u0acd\u0ab0\u0acb\u0aae|\u0aac\u0acd\u0ab0\u0abe\u0a89\u0a9d\u0ab0"
        )
    ),
    Cmd(
        47, Cat.INTERNET, "Open a website",
        t(
            "open website|go to|website|visit|\u0935\u0947\u092c\u0938\u093e\u0907\u091f \u0916\u094b\u0932\u094b" +
            "|\u0935\u0947\u092c\u0938\u093e\u0907\u091f|\u0ab5\u0ac7\u0aac\u0ab8\u0abe\u0a87\u0a9f \u0a96\u0acb" +
            "\u0ab2\u0acb|\u0ab5\u0ac7\u0aac\u0ab8\u0abe\u0a87\u0a9f"
        ), prio = 1
    ),
    Cmd(
        48, Cat.INTERNET, "Weather",
        t(
            "weather|temperature|mausam|\u092e\u094c\u0938\u092e|\u0924\u093e\u092a\u092e\u093e\u0928|" +
            "\u0ab9\u0ab5\u0abe\u0aae\u0abe\u0aa8|\u0aa4\u0abe\u0aaa\u0aae\u0abe\u0aa8|\u0ab5\u0abe\u0aa4\u0abe" +
            "\u0ab5\u0ab0\u0aa3"
        ), prio = 1
    ),
    Cmd(
        49, Cat.INTERNET, "News",
        t(
            "news|today news|samachar|\u0938\u092e\u093e\u091a\u093e\u0930|\u0928\u094d\u092f\u0942\u091c\u093c" +
            "|\u0916\u092c\u0930|\u0a96\u0aac\u0ab0|\u0ab8\u0aae\u0abe\u0a9a\u0abe\u0ab0|" +
            "\u0aa8\u0acd\u0aaf\u0ac2\u0a9d"
        ), prio = 1
    ),
    Cmd(
        50, Cat.INTERNET, "Cricket score",
        t(
            "cricket score|cricket|ipl score|live score|\u0915\u094d\u0930\u093f\u0915\u0947\u091f \u0938\u094d" +
            "\u0915\u094b\u0930|\u0915\u094d\u0930\u093f\u0915\u0947\u091f|\u0a95\u0acd\u0ab0\u0abf\u0a95\u0ac7" +
            "\u0a9f \u0ab8\u0acd\u0a95\u0acb\u0ab0|\u0a95\u0acd\u0ab0\u0abf\u0a95\u0ac7\u0a9f"
        ), prio = 2
    ),
    Cmd(
        51, Cat.INTERNET, "YouTube search",
        t(
            "youtube search|search on youtube|youtube par search|\u092f\u0942\u091f\u094d\u092f\u0942\u092c \u092a" +
            "\u0930 \u0938\u0930\u094d\u091a|\u092f\u0942\u091f\u094d\u092f\u0942\u092c \u0938\u0930\u094d\u091a" +
            "|\u0aaf\u0ac1\u0a9f\u0acd\u0aaf\u0ac1\u0aac \u0ab8\u0ab0\u0acd\u0a9a"
        ), prio = 2
    ),
    Cmd(
        52, Cat.INTERNET, "Translate",
        t(
            "translate|translation|anuvad|\u0905\u0928\u0941\u0935\u093e\u0926|\u091f\u094d\u0930\u093e\u0902" +
            "\u0938\u0932\u0947\u091f|\u0a85\u0aa8\u0ac1\u0ab5\u0abe\u0aa6|\u0a9f\u0acd\u0ab0\u0abe\u0aa8\u0acd" +
            "\u0ab8\u0ab2\u0ac7\u0a9f"
        ), prio = 1
    ),
    Cmd(
        53, Cat.INTERNET, "Wikipedia",
        t(
            "wikipedia|wiki|who is|what is|define|meaning of|\u0935\u093f\u0915\u093f\u092a\u0940\u0921\u093f" +
            "\u092f\u093e|\u0915\u094c\u0928 \u0939\u0948|\u0915\u094d\u092f\u093e \u0939\u0948|" +
            "\u0ab5\u0abf\u0a95\u0abf\u0aaa\u0ac0\u0aa1\u0abf\u0aaf\u0abe|\u0a95\u0acb\u0aa3 \u0a9b\u0ac7|" +
            "\u0ab6\u0ac1\u0a82 \u0a9b\u0ac7"
        ), prio = 1
    ),
    Cmd(
        54, Cat.INTERNET, "Image search",
        t(
            "image search|images of|pictures of|photos of|\u0907\u092e\u0947\u091c \u0938\u0930\u094d\u091a|" +
            "\u0924\u0938\u094d\u0935\u0940\u0930\u0947\u0902|\u0aab\u0acb\u0a9f\u0abe \u0ab6\u0acb\u0aa7\u0acb" +
            "|\u0aa4\u0ab8\u0ab5\u0ac0\u0ab0\u0acb"
        ), prio = 2
    ),
    Cmd(
        55, Cat.AI, "Ask the AI",
        t(
            "ask ai|ask kd|ai se pucho|ai ask|\u090f\u0906\u0908 \u0938\u0947 \u092a\u0942\u091b\u094b|" +
            "\u090f\u0906\u0908|\u0a8f\u0a86\u0a88 \u0aa8\u0ac7 \u0aaa\u0ac2\u0a9b\u0acb|" +
            "\u0a8f\u0a86\u0a88|tell me about|explain|samjhao|\u0938\u092e\u091d\u093e\u0913|" +
            "\u0ab8\u0aae\u0a9c\u0abe\u0ab5\u0acb"
        ), prio = 2
    ),
    Cmd(
        56, Cat.AI, "Tell a joke",
        t(
            "joke|tell me a joke|chutkula|jokes|\u091a\u0941\u091f\u0915\u0941\u0932\u093e|" +
            "\u091c\u094b\u0915|\u0a9a\u0ac1\u0a9f\u0a95\u0ac1\u0ab2\u0acb|\u0a9c\u0acb\u0a95"
        ), prio = 2
    ),
    Cmd(
        57, Cat.AI, "Who are you",
        t(
            "who are you|your name|tum kaun ho|\u0924\u0941\u092e \u0915\u094c\u0928 \u0939\u094b|" +
            "\u0906\u092a\u0915\u093e \u0928\u093e\u092e|\u0924\u0941\u092e\u094d\u0939\u093e\u0930\u093e \u0928" +
            "\u093e\u092e|\u0aa4\u0aae\u0ac7 \u0a95\u0acb\u0aa3 \u0a9b\u0acb|\u0aa4\u0abe\u0ab0\u0ac1\u0a82 \u0aa8" +
            "\u0abe\u0aae|\u0aa4\u0aae\u0abe\u0ab0\u0ac1\u0a82 \u0aa8\u0abe\u0aae"
        ), prio = 2
    ),
    Cmd(
        58, Cat.AI, "Greeting",
        t(
            "hello|hi|namaste|good morning|good evening|\u0928\u092e\u0938\u094d\u0924\u0947|" +
            "\u0938\u0941\u092a\u094d\u0930\u092d\u093e\u0924|\u0928\u092e\u0938\u094d\u0915\u093e\u0930|" +
            "\u0aa8\u0aae\u0ab8\u0acd\u0aa4\u0ac7|\u0ab8\u0ac1\u0aaa\u0acd\u0ab0\u0aad\u0abe\u0aa4"
        ), prio = 2
    ),
    Cmd(
        59, Cat.AI, "Thank you",
        t(
            "thank you|thanks|shukriya|dhanyavad|\u0927\u0928\u094d\u092f\u0935\u093e\u0926|" +
            "\u0936\u0941\u0915\u094d\u0930\u093f\u092f\u093e|\u0a86\u0aad\u0abe\u0ab0|\u0aa7\u0aa8\u0acd\u0aaf" +
            "\u0ab5\u0abe\u0aa6"
        ), prio = 2
    ),
    Cmd(
        60, Cat.AI, "How are you",
        t(
            "how are you|kaise ho|aap kaise ho|\u0915\u0948\u0938\u0947 \u0939\u094b|\u0906\u092a \u0915\u0948" +
            "\u0938\u0947 \u0939\u094b|\u0a95\u0ac7\u0aae \u0a9b\u0acb|\u0a95\u0ac7\u0aae \u0a9b\u0ac7"
        ), prio = 2
    ),
    Cmd(
        61, Cat.TIME, "Time",
        t(
            "what time|time|current time|samay|kitne baje|\u0938\u092e\u092f|\u0915\u093f\u0924\u0928\u0947 \u092c" +
            "\u091c\u0947|\u091f\u093e\u0907\u092e|\u0ab8\u0aae\u0aaf|\u0a95\u0ac7\u0a9f\u0ab2\u0abe \u0ab5\u0abe" +
            "\u0a97\u0acd\u0aaf\u0abe|\u0a9f\u0abe\u0a87\u0aae"
        ), prio = 2
    ),
    Cmd(
        62, Cat.TIME, "Date",
        t(
            "date|today's date|todays date|aaj ki tarikh|\u0924\u093e\u0930\u0940\u0916|\u0906\u091c \u0915\u0940" +
            " \u0924\u093e\u0930\u0940\u0916|\u0924\u093f\u0925\u093f|\u0aa4\u0abe\u0ab0\u0ac0\u0a96|" +
            "\u0a86\u0a9c\u0aa8\u0ac0 \u0aa4\u0abe\u0ab0\u0ac0\u0a96"
        ), prio = 2
    ),
    Cmd(
        63, Cat.TIME, "Day",
        t(
            "what day|which day|day today|aaj kaun sa din|\u0915\u094c\u0928 \u0938\u093e \u0926\u093f\u0928|" +
            "\u0906\u091c \u0915\u094c\u0928 \u0938\u093e \u0926\u093f\u0928|\u0a95\u0aaf\u0acb \u0ab5\u0abe\u0ab0" +
            "|\u0a86\u0a9c\u0ac7 \u0a95\u0aaf\u0acb \u0ab5\u0abe\u0ab0|\u0a95\u0aaf\u0acb \u0aa6\u0abf\u0ab5\u0ab8"
        ), prio = 3
    ),
    Cmd(
        64, Cat.TIME, "Set reminder",
        t(
            "remind me|set reminder|reminder|yaad dilao|\u092f\u093e\u0926 \u0926\u093f\u0932\u093e\u0913|" +
            "\u0930\u093f\u092e\u093e\u0907\u0902\u0921\u0930|\u0aaf\u0abe\u0aa6 \u0a85\u0aaa\u0abe\u0ab5\u0acb" +
            "|\u0ab0\u0abf\u0aae\u0abe\u0a87\u0aa8\u0acd\u0aa1\u0ab0"
        ), prio = 2
    ),
    Cmd(
        65, Cat.TIME, "Set timer",
        t(
            "set timer|timer|start timer|\u091f\u093e\u0907\u092e\u0930|\u0a9f\u0abe\u0a87\u0aae\u0ab0|" +
            "\u0a9f\u0abe\u0a88\u0aae\u0ab0"
        ), prio = 2
    ),
    Cmd(
        66, Cat.TIME, "Show timers",
        t(
            "show timers|my timers|\u091f\u093e\u0907\u092e\u0930 \u0926\u093f\u0916\u093e\u0913|" +
            "\u0a9f\u0abe\u0a87\u0aae\u0ab0 \u0aac\u0aa4\u0abe\u0ab5\u0acb"
        ), prio = 3
    ),
    Cmd(
        67, Cat.TIME, "Add note",
        t(
            "note|take a note|add note|write note|make a note|\u0928\u094b\u091f|\u0928\u094b\u091f \u0915\u0930" +
            "\u094b|\u0928\u094b\u091f \u0932\u093f\u0916\u094b|\u0aa8\u0acb\u0a82\u0aa7|" +
            "\u0aa8\u0acb\u0a82\u0aa7 \u0a95\u0ab0\u0acb|\u0aa8\u0acb\u0a82\u0aa7 \u0ab2\u0a96\u0acb"
        ), prio = 2
    ),
    Cmd(
        68, Cat.TIME, "Read notes",
        t(
            "read notes|my notes|show notes|read my notes|\u0928\u094b\u091f\u094d\u0938 \u092a\u0922\u093c\u094b" +
            "|\u092e\u0947\u0930\u0947 \u0928\u094b\u091f\u094d\u0938|\u0aa8\u0acb\u0a82\u0aa7\u0acb \u0ab5\u0abe" +
            "\u0a82\u0a9a\u0acb|\u0aae\u0abe\u0ab0\u0ac0 \u0aa8\u0acb\u0a82\u0aa7\u0acb"
        ), prio = 3
    ),
    Cmd(
        69, Cat.ALARMS, "Set alarm",
        t(
            "set alarm|alarm|wake me|alarm lagao|\u0905\u0932\u093e\u0930\u094d\u092e|\u0905\u0932\u093e\u0930" +
            "\u094d\u092e \u0932\u0917\u093e\u0913|\u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae|\u0a85\u0ab2\u0abe\u0ab0" +
            "\u0acd\u0aae \u0aae\u0ac2\u0a95\u0acb"
        ), prio = 2
    ),
    Cmd(
        70, Cat.ALARMS, "Show alarms",
        t(
            "show alarms|my alarms|alarms list|\u0905\u0932\u093e\u0930\u094d\u092e \u0926\u093f\u0916\u093e\u0913" +
            "|\u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae \u0aac\u0aa4\u0abe\u0ab5\u0acb"
        ), prio = 3
    ),
    Cmd(
        71, Cat.ALARMS, "Open calendar",
        t(
            "open calendar|calendar|\u0915\u0948\u0932\u0947\u0902\u0921\u0930|\u0a95\u0ac7\u0ab2\u0ac7\u0aa8" +
            "\u0acd\u0aa1\u0ab0"
        ), prio = 2
    ),
    Cmd(
        72, Cat.ALARMS, "Add calendar event",
        t(
            "add event|new event|schedule meeting|calendar event|create event|\u0907\u0935\u0947\u0902\u091f " +
            "\u091c\u094b\u0921\u093c\u094b|\u0a87\u0ab5\u0ac7\u0aa8\u0acd\u0a9f \u0a89\u0aae\u0ac7\u0ab0\u0acb" +
            "|\u092e\u0940\u091f\u093f\u0902\u0917"
        ), prio = 3
    ),
    Cmd(
        73, Cat.ALARMS, "Dismiss alarm",
        t(
            "dismiss alarm|stop alarm|cancel alarm|alarm band|\u0905\u0932\u093e\u0930\u094d\u092e \u092c\u0902" +
            "\u0926|\u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae \u0aac\u0a82\u0aa7"
        ), prio = 3
    ),
    Cmd(
        74, Cat.ALARMS, "Snooze alarm",
        t(
            "snooze|snooze alarm|\u0938\u094d\u0928\u0942\u091c\u093c|\u0ab8\u0acd\u0aa8\u0ac2\u0a9d"
        ), prio = 3
    ),
    Cmd(
        75, Cat.DEVICE, "Battery level",
        t(
            "battery|battery level|battery percentage|how much battery|\u092c\u0948\u091f\u0930\u0940|" +
            "\u092c\u0948\u091f\u0930\u0940 \u0915\u093f\u0924\u0928\u0940|\u0aac\u0ac7\u0a9f\u0ab0\u0ac0|" +
            "\u0aac\u0ac7\u0a9f\u0ab0\u0ac0 \u0a95\u0ac7\u0a9f\u0ab2\u0ac0"
        ), prio = 2
    ),
    Cmd(
        76, Cat.DEVICE, "Charging status",
        t(
            "is charging|charging status|am i charging|charge ho raha|\u091a\u093e\u0930\u094d\u091c \u0939\u094b" +
            " \u0930\u0939\u093e|\u0a9a\u0abe\u0ab0\u0acd\u0a9c \u0aa5\u0abe\u0aaf \u0a9b\u0ac7|" +
            "\u0a9a\u0abe\u0ab0\u0acd\u0a9c\u0abf\u0a82\u0a97"
        ), prio = 3
    ),
    Cmd(
        77, Cat.DEVICE, "Storage",
        t(
            "storage|memory space|free space|\u0938\u094d\u091f\u094b\u0930\u0947\u091c|\u0aab\u0acd\u0ab0\u0ac0" +
            " \u0ab8\u0acd\u0aaa\u0ac7\u0ab8|\u0ab8\u0acd\u0a9f\u0acb\u0ab0\u0ac7\u0a9c"
        ), prio = 2
    ),
    Cmd(
        78, Cat.DEVICE, "Device info",
        t(
            "device info|phone model|android version|about this phone|\u092b\u094b\u0928 \u092e\u0949\u0921\u0932" +
            "|\u0aa1\u0abf\u0ab5\u0abe\u0a87\u0ab8 \u0aae\u0abe\u0ab9\u0abf\u0aa4\u0ac0|\u0aab\u0acb\u0aa8 \u0aae" +
            "\u0acb\u0aa1\u0ac7\u0ab2"
        ), prio = 2
    ),
    Cmd(
        79, Cat.DEVICE, "Network status",
        t(
            "internet status|am i online|am i offline|network status|internet chalu|\u0907\u0902\u091f\u0930\u0928" +
            "\u0947\u091f \u0939\u0948|\u0a87\u0aa8\u0acd\u0a9f\u0ab0\u0aa8\u0ac7\u0a9f \u0a9b\u0ac7|" +
            "\u0a87\u0aa8\u0acd\u0a9f\u0ab0\u0aa8\u0ac7\u0a9f"
        ), prio = 2
    ),
    Cmd(
        80, Cat.DEVICE, "Open Settings",
        t(
            "open settings|settings|settings kholo|\u0938\u0947\u091f\u093f\u0902\u0917|\u0938\u0947\u091f\u093f" +
            "\u0902\u0917\u094d\u0938|\u0ab8\u0ac7\u0a9f\u0abf\u0a82\u0a97|\u0ab8\u0ac7\u0a9f\u0abf\u0a82\u0a97" +
            "\u0acd\u0ab8"
        ), prio = 1
    ),
    Cmd(
        81, Cat.NAVIGATION, "Navigate",
        t(
            "navigate to|navigate|directions to|take me to|route to|raasta|\u0930\u093e\u0938\u094d\u0924\u093e" +
            "|\u0928\u0947\u0935\u093f\u0917\u0947\u091f|\u0930\u093e\u0938\u094d\u0924\u093e \u092c\u0924\u093e" +
            "\u0913|\u0aa8\u0ac7\u0ab5\u0abf\u0a97\u0ac7\u0a9f|\u0ab0\u0ab8\u0acd\u0aa4\u0acb|" +
            "\u0ab0\u0ab8\u0acd\u0aa4\u0acb \u0aac\u0aa4\u0abe\u0ab5\u0acb"
        ), prio = 1
    ),
    Cmd(
        82, Cat.NAVIGATION, "Nearby places",
        t(
            "nearby|near me|nearest|najik|\u0928\u091c\u093c\u0926\u0940\u0915|\u0928\u091c\u0926\u0940\u0915" +
            "|\u092a\u093e\u0938 \u092e\u0947\u0902|\u0aa8\u0a9c\u0ac0\u0a95|\u0aa8\u0a9c\u0ac0\u0a95\u0aa8\u0ac1" +
            "\u0a82"
        ), prio = 2
    ),
    Cmd(
        83, Cat.NAVIGATION, "Open Maps",
        t(
            "open maps|maps|google maps|map kholo|\u092e\u0948\u092a|\u0928\u0915\u094d\u0936\u093e|" +
            "\u0aae\u0ac7\u0aaa|\u0aa8\u0a95\u0ab6\u0acb"
        ), prio = 2
    ),
    Cmd(
        84, Cat.NAVIGATION, "Show my location",
        t(
            "my location|where am i|show my location|main kahan hoon|\u092e\u0947\u0930\u0940 \u0932\u094b\u0915" +
            "\u0947\u0936\u0928|\u092e\u0948\u0902 \u0915\u0939\u093e\u0902 \u0939\u0942\u0902|" +
            "\u0aae\u0abe\u0ab0\u0ac1\u0a82 \u0ab2\u0acb\u0a95\u0ac7\u0ab6\u0aa8|\u0ab9\u0ac1\u0a82 \u0a95\u0acd" +
            "\u0aaf\u0abe\u0a82 \u0a9b\u0ac1\u0a82"
        ), prio = 3
    ),
    Cmd(
        85, Cat.PRODUCTIVITY, "Open calculator",
        t(
            "open calculator|calculator|\u0915\u0948\u0932\u0915\u0941\u0932\u0947\u091f\u0930|" +
            "\u0a95\u0ac7\u0ab2\u0acd\u0a95\u0acd\u0aaf\u0ac1\u0ab2\u0ac7\u0a9f\u0ab0"
        ), prio = 2
    ),
    Cmd(
        86, Cat.PRODUCTIVITY, "Calculate",
        t(
            "calculate|calc|compute|hisab|\u0917\u0923\u0928\u093e|\u0939\u093f\u0938\u093e\u092c|" +
            "\u0a97\u0aa3\u0aa4\u0ab0\u0ac0|\u0ab9\u0abf\u0ab8\u0abe\u0aac"
        ), prio = 2
    ),
    Cmd(
        87, Cat.PRODUCTIVITY, "Open Files",
        t(
            "open files|file manager|files|\u092b\u093e\u0907\u0932\u094d\u0938|\u0aab\u0abe\u0a87\u0ab2\u0acd" +
            "\u0ab8|\u0aab\u0abe\u0a87\u0ab2 \u0aae\u0ac7\u0aa8\u0ac7\u0a9c\u0ab0"
        ), prio = 2
    ),
    Cmd(
        88, Cat.PRODUCTIVITY, "Install an app",
        t(
            "install|download app|install app|\u0907\u0902\u0938\u094d\u091f\u0949\u0932|" +
            "\u0a87\u0aa8\u0acd\u0ab8\u0acd\u0a9f\u0acb\u0ab2"
        ), prio = 2
    ),
    Cmd(
        89, Cat.PRODUCTIVITY, "Open Play Store",
        t(
            "play store|\u092a\u094d\u0932\u0947 \u0938\u094d\u091f\u094b\u0930|\u0aaa\u0acd\u0ab2\u0ac7 \u0ab8" +
            "\u0acd\u0a9f\u0acb\u0ab0"
        ), prio = 2
    ),
    Cmd(
        90, Cat.PRODUCTIVITY, "Developer options",
        t(
            "developer options|\u0921\u0947\u0935\u0932\u092a\u0930 \u0911\u092a\u094d\u0936\u0928|" +
            "\u0aa1\u0ac7\u0ab5\u0ab2\u0aaa\u0ab0 \u0a93\u0aaa\u0acd\u0ab6\u0aa8"
        ), prio = 2
    ),
    Cmd(
        91, Cat.CONTROL, "Start background assistant",
        t(
            "start background assistant|start assistant|background assistant on|background mode on|" +
            "assistant chalu karo|\u092c\u0948\u0915\u0917\u094d\u0930\u093e\u0909\u0902\u0921 \u0905\u0938\u093f" +
            "\u0938\u094d\u091f\u0947\u0902\u091f \u091a\u093e\u0932\u0942|\u0905\u0938\u093f\u0938\u094d\u091f" +
            "\u0947\u0902\u091f \u091a\u093e\u0932\u0942 \u0915\u0930\u094b|\u0aac\u0ac7\u0a95\u0a97\u0acd\u0ab0" +
            "\u0abe\u0a89\u0aa8\u0acd\u0aa1 \u0a86\u0ab8\u0abf\u0ab8\u0acd\u0a9f\u0aa8\u0acd\u0a9f \u0a9a\u0abe" +
            "\u0ab2\u0ac1|\u0a86\u0ab8\u0abf\u0ab8\u0acd\u0a9f\u0aa8\u0acd\u0a9f \u0a9a\u0abe\u0ab2\u0ac1 \u0a95" +
            "\u0ab0\u0acb"
        ), prio = 4
    ),
    Cmd(
        92, Cat.CONTROL, "Stop background assistant",
        t(
            "stop background assistant|stop assistant|background assistant off|background mode off|" +
            "assistant band karo|\u092c\u0948\u0915\u0917\u094d\u0930\u093e\u0909\u0902\u0921 \u0905\u0938\u093f" +
            "\u0938\u094d\u091f\u0947\u0902\u091f \u092c\u0902\u0926|\u0905\u0938\u093f\u0938\u094d\u091f\u0947" +
            "\u0902\u091f \u092c\u0902\u0926 \u0915\u0930\u094b|\u0aac\u0ac7\u0a95\u0a97\u0acd\u0ab0\u0abe\u0a89" +
            "\u0aa8\u0acd\u0aa1 \u0a86\u0ab8\u0abf\u0ab8\u0acd\u0a9f\u0aa8\u0acd\u0a9f \u0aac\u0a82\u0aa7|" +
            "\u0a86\u0ab8\u0abf\u0ab8\u0acd\u0a9f\u0aa8\u0acd\u0a9f \u0aac\u0a82\u0aa7 \u0a95\u0ab0\u0acb"
        ), prio = 4
    ),
    Cmd(
        93, Cat.CONTROL, "Activate wake word",
        t(
            "activate wake word|enable wake word|wake word on|wake word chalu|\u0935\u0947\u0915 \u0935\u0930" +
            "\u094d\u0921 \u091a\u093e\u0932\u0942|\u0935\u0947\u0915 \u0935\u0930\u094d\u0921 \u090f\u0915\u094d" +
            "\u091f\u093f\u0935\u0947\u091f|\u0ab5\u0ac7\u0a95 \u0ab5\u0ab0\u0acd\u0aa1 \u0a9a\u0abe\u0ab2\u0ac1" +
            "|\u0ab5\u0ac7\u0a95 \u0ab5\u0ab0\u0acd\u0aa1 \u0a8f\u0a95\u0acd\u0a9f\u0abf\u0ab5\u0ac7\u0a9f"
        ), prio = 4
    ),
    Cmd(
        94, Cat.CONTROL, "Deactivate wake word",
        t(
            "deactivate wake word|disable wake word|wake word off|wake word band|\u0935\u0947\u0915 \u0935\u0930" +
            "\u094d\u0921 \u092c\u0902\u0926|\u0935\u0947\u0915 \u0935\u0930\u094d\u0921 \u0921\u093f\u090f\u0915" +
            "\u094d\u091f\u093f\u0935\u0947\u091f|\u0ab5\u0ac7\u0a95 \u0ab5\u0ab0\u0acd\u0aa1 \u0aac\u0a82\u0aa7" +
            "|\u0ab5\u0ac7\u0a95 \u0ab5\u0ab0\u0acd\u0aa1 \u0aa1\u0abf\u0a8f\u0a95\u0acd\u0a9f\u0abf\u0ab5\u0ac7" +
            "\u0a9f"
        ), prio = 4
    ),
    Cmd(
        95, Cat.CONTROL, "Start continuous listening",
        t(
            "start continuous listening|continuous listening|keep listening|listen continuously|" +
            "\u0932\u0917\u093e\u0924\u093e\u0930 \u0938\u0941\u0928\u094b|\u0938\u0941\u0928\u0924\u0947 \u0930" +
            "\u0939\u094b|\u0915\u0902\u091f\u093f\u0928\u094d\u092f\u0942\u0905\u0938 \u0932\u093f\u0938\u0928" +
            "\u093f\u0902\u0917|\u0ab8\u0aa4\u0aa4 \u0ab8\u0abe\u0a82\u0aad\u0ab3\u0acb|\u0ab8\u0abe\u0a82\u0aad" +
            "\u0ab3\u0aa4\u0abe \u0ab0\u0ab9\u0acb"
        ), prio = 4
    ),
    Cmd(
        96, Cat.CONTROL, "Stop listening",
        t(
            "stop listening|stop listen|listening band karo|\u0938\u0941\u0928\u0928\u093e \u092c\u0902\u0926" +
            " \u0915\u0930\u094b|\u0938\u0941\u0928\u0928\u093e \u092c\u0902\u0926|\u0ab8\u0abe\u0a82\u0aad\u0ab3" +
            "\u0ab5\u0abe\u0aa8\u0ac1\u0a82 \u0aac\u0a82\u0aa7 \u0a95\u0ab0\u0acb|\u0ab8\u0abe\u0a82\u0aad\u0ab3" +
            "\u0ab5\u0abe\u0aa8\u0ac1\u0a82 \u0aac\u0a82\u0aa7"
        ), prio = 4
    ),
    Cmd(
        97, Cat.CONTROL, "Switch to offline mode",
        t(
            "switch to offline mode|offline mode|go offline|\u0911\u092b\u0932\u093e\u0907\u0928 \u092e\u094b" +
            "\u0921|\u0a93\u0aab\u0ab2\u0abe\u0a87\u0aa8 \u0aae\u0acb\u0aa1"
        ), prio = 4
    ),
    Cmd(
        98, Cat.CONTROL, "Switch to online mode",
        t(
            "switch to online mode|online mode|go online|\u0911\u0928\u0932\u093e\u0907\u0928 \u092e\u094b\u0921" +
            "|\u0a93\u0aa8\u0ab2\u0abe\u0a87\u0aa8 \u0aae\u0acb\u0aa1"
        ), prio = 4
    ),
    Cmd(
        99, Cat.CONTROL, "Repeat last answer",
        t(
            "repeat your last answer|repeat last answer|repeat that|say that again|repeat|" +
            "\u092b\u093f\u0930 \u0938\u0947 \u092c\u094b\u0932\u094b|\u0926\u094b\u0939\u0930\u093e\u0913|" +
            "\u091c\u0935\u093e\u092c \u0926\u094b\u0939\u0930\u093e\u0913|\u0aab\u0ab0\u0ac0 \u0aac\u0acb\u0ab2" +
            "\u0acb|\u0aab\u0ab0\u0ac0\u0aa5\u0ac0 \u0aac\u0acb\u0ab2\u0acb|\u0a9c\u0ab5\u0abe\u0aac \u0aab\u0ab0" +
            "\u0ac0"
        ), prio = 4
    ),
    Cmd(
        100, Cat.CONTROL, "Go to sleep KD",
        t(
            "go to sleep kd|go to sleep|sleep kd|sleep mode|so jao|\u0938\u094b \u091c\u093e\u0913 \u0915\u0947" +
            "\u0921\u0940|\u0938\u094b \u091c\u093e\u0913|\u0a8a\u0a82\u0a98\u0ac0 \u0a9c\u0abe|" +
            "\u0ab8\u0ac2\u0a88 \u0a9c\u0abe|\u0ab8\u0ac2\u0a88 \u0a9c\u0abe\u0a93"
        ), prio = 4
    ),
    Cmd(
        101, Cat.APPS, "Open any installed app",
        t(
            "open|launch|start|kholo|khol|chalu karo|\u0916\u094b\u0932\u094b|\u0916\u094b\u0932|" +
            "\u091a\u093e\u0932\u0942 \u0915\u0930\u094b|\u0a96\u0acb\u0ab2\u0acb|\u0a96\u0acb\u0ab2|" +
            "\u0ab6\u0ab0\u0ac2 \u0a95\u0ab0\u0acb"
        ), prio = -1
    ),
    Cmd(
        102, Cat.APPS, "Uninstall an app",
        t(
            "uninstall|remove app|delete app|\u0905\u0928\u0907\u0902\u0938\u094d\u091f\u0949\u0932|" +
            "\u0910\u092a \u0939\u091f\u093e\u0913|\u0a85\u0aa8\u0a87\u0aa8\u0acd\u0ab8\u0acd\u0a9f\u0acb\u0ab2" +
            "|\u0a8f\u0aaa \u0a95\u0abe\u0aa2\u0ac0 \u0aa8\u0abe\u0a96\u0acb"
        ), confirm = true, prio = 2
    ),
    Cmd(
        103, Cat.APPS, "App info",
        t(
            "app info|app details|\u0910\u092a \u091c\u093e\u0928\u0915\u093e\u0930\u0940|" +
            "\u0a8f\u0aaa \u0aae\u0abe\u0ab9\u0abf\u0aa4\u0ac0"
        ), prio = 2
    ),
    Cmd(
        104, Cat.APPS, "Help and command list",
        t(
            "help|commands|what can you do|\u092e\u0926\u0926|\u0915\u094d\u092f\u093e \u0915\u0930 \u0938\u0915" +
            "\u0924\u0947 \u0939\u094b|\u0aae\u0aa6\u0aa6|\u0aa4\u0ac1\u0a82 \u0ab6\u0ac1\u0a82 \u0a95\u0ab0\u0ac0" +
            " \u0ab6\u0a95\u0ac7"
        ), prio = 3
    )
)
