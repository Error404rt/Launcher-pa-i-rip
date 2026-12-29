// SPDX-License-Identifier: AGPL-3.0-or-later
@file:Suppress("unused")

package app.everythinglauncher.patches

import app.reseam.patch.ExternalPatch
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.methods
import app.reseam.patch.patch

private val playLicenseClass = klass("playLicense") {
    strings("version", "licensed", "PlayLicense")
}

private val licenseGetters = methods("licenseGetters") {
    inClass(playLicenseClass)
    returns(Type.Boolean)
    flags(AccessFlags.STATIC)
    paramCount(0)
}

val bypassPlayLicense = patch(EverythingLauncherPatchStrings.bypassPlayLicense) {
    description(EverythingLauncherPatchStrings.bypassPlayLicenseDescription)
    dependsOn(ExternalPatch("identity-crisis", "top.madkarma.patches.universal.pairip.removePairip"))
    dependsOn(ExternalPatch("reseam-patches", "app.reseam.patches.universal.reportPlayStoreInstaller"))
    compatibleWith("dev.narikdesign.everythinglauncher")

    execute {
        licenseGetters.forEach { alwaysReturn(true) }
        log.info("Forced ${licenseGetters.all.size} license getters to return true")
    }
}
