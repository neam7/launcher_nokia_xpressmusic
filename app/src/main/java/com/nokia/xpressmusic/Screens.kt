package com.nokia.xpressmusic

/** Every screen of the launcher and where Back leads from it. */
internal enum class Screen(val parent: () -> Screen = { Home }) {
    Home,
    NoticeAsk,
    NoticeAccess,
    /** The touch phone's number pad; the keypad phone dials on the home screen. */
    Dialer,
    GoTo,
    Menu,
    Media({ Menu }),
    Organiser({ Menu }),
    Applications({ Menu }),
    Notifications({ Applications }),
    Apps({ Applications }),
    Messages({ Menu }),
    Thread({ Messages }),
    Message({ Messages }),
    SendConfirm({ Message }),
    Contacts({ Menu }),
    Contact({ Contacts }),
    NewContact({ Contacts }),
    CallLog({ Menu }),
    Number({ CallLog }),
    Gallery({ Menu }),
    Photo({ Gallery }),
    Games({ Applications }),
    Snake({ Games }),
    Pinball({ Games }),
    Spider({ Games }),
    SpiderLevel({ Spider }),
    Mines({ Games }),
    Arcade({ Games }),
    Music({ Menu }),
    NowPlaying({ Music }),
    Tracks({ Music }),
    Groups({ Music }),
    Playlists({ Music }),
    PlaylistAdd({ Tracks }),
    SoundPresets({ Music }),
    Settings({ Menu }),
    Name({ Settings }),
    Theme({ Settings }),
    Tones({ Settings }),
    TonePick({ Tones }),
    KeySound({ Tones }),
    Language({ Settings }),
    Restore({ Settings }),
    About({ Settings }),
    Radio({ Menu }),
    Scanner,
    LockSetup({ Menu }),
    Connections({ Applications }),
    Codes({ Applications }),
    Code;

    /** Games draw their own picture, so they get a shorter keyboard. */
    val isGame get() = this == Snake || this == Pinball || this == Spider || this == Mines || this == Arcade

    /** Only the phone's own screens show the names on its front; built-in apps use the whole display. */
    val showsName get() = this == Home || this == NoticeAsk || this == GoTo || this == Menu ||
        this == Settings || parent() == Settings
}
