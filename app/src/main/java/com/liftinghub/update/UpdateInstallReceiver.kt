package com.liftinghub.update

/**
 * The manifest's `.update.UpdateInstallReceiver` entry resolves in the app's root package; the
 * receiver's implementation lives with the update code in
 * [com.liftinghub.ui.update.UpdateInstallReceiver], and this one-line subclass keeps the exact
 * manifest name the human authorized.
 */
class UpdateInstallReceiver : com.liftinghub.ui.update.UpdateInstallReceiver()
