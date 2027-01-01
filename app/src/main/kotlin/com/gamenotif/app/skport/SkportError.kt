// User-facing SKPORT failures; their details carry no token or account data so they are safe to show and store.
package com.gamenotif.app.skport

import com.gamenotif.app.link.LinkException
import com.gamenotif.app.link.LinkMessage
import com.gamenotif.app.link.LinkStatus

enum class SkportError(val message: LinkMessage) {
    TOKEN_INVALID(LinkMessage.SKPORT_TOKEN_INVALID),
    SESSION_EXPIRED(LinkMessage.SKPORT_SESSION_EXPIRED),
    NO_ROLE(LinkMessage.SKPORT_NO_ROLE),
    NETWORK(LinkMessage.SKPORT_NETWORK),
    UNEXPECTED(LinkMessage.SKPORT_UNEXPECTED),
}

class SkportException(val error: SkportError, detail: String? = null) :
    LinkException(error.name, LinkStatus(error.message, detail.orEmpty()))
