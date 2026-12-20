package pk.lockbizz.helper

/** Every sentence the shop owner sees, in English and Urdu. */
class Tx(val en: String, val ur: String) {
    fun get(urdu: Boolean) = if (urdu) ur else en
}

object Texts {
    val title = Tx("Lockbizz TV Helper", "لاک بِز ٹی وی ہیلپر")
    val intro = Tx(
        "Puts the Lockbizz TV app on the TV and stops the customer from removing it. No cable needed.",
        "ٹی وی پر لاک بِز ٹی وی ایپ لگاتا ہے، پھر گاہک اسے ہٹا نہیں سکتا۔ کیبل کی ضرورت نہیں۔"
    )
    val step1 = Tx("Connect this phone and the TV to the same Wi-Fi (or the TV to this phone's hotspot).", "اس فون اور ٹی وی کو ایک ہی وائی فائی سے جوڑیں (یا ٹی وی کو اس فون کے ہاٹ اسپاٹ سے)۔")
    val step2 = Tx("On the TV: Settings → Developer options → turn on USB debugging (and Network debugging if you see it).", "ٹی وی پر: سیٹنگز ← ڈیولپر آپشنز ← USB debugging آن کریں (اور Network debugging بھی، اگر نظر آئے)۔")
    val step3 = Tx("Tap the green button, then press OK on the TV when it asks.", "سبز بٹن دبائیں، پھر جب ٹی وی پوچھے تو ریموٹ سے OK دبائیں۔")
    val button = Tx("Install and activate TV", "ایپ لگائیں اور ٹی وی ایکٹیویٹ کریں")
    val again = Tx("Try again", "دوبارہ کوشش کریں")
    val another = Tx("Set up another TV", "ایک اور ٹی وی سیٹ کریں")
    val ipLabel = Tx("TV address (only if the TV is not found by itself)", "ٹی وی کا ایڈریس (صرف اگر ٹی وی خود نہ ملے)")
    val badIp = Tx("That is not a TV address. It looks like 192.168.1.25.", "یہ ٹی وی کا ایڈریس نہیں ہے۔ یہ اس طرح ہوتا ہے: 192.168.1.25")
    val language = Tx("اردو", "English")

    val find = Tx("Looking for the TV on this Wi-Fi…", "اس وائی فائی پر ٹی وی تلاش کیا جا رہا ہے…")
    val approve = Tx("Look at the TV. If it asks “Allow debugging?”, tick “Always allow” and press OK with the remote.", "ٹی وی کی اسکرین دیکھیں۔ اگر “Allow debugging?” پوچھے تو “Always allow” پر نشان لگا کر ریموٹ سے OK دبائیں۔")
    val download = Tx("Getting the Lockbizz TV app…", "لاک بِز ٹی وی ایپ حاصل کی جا رہی ہے…")
    val install = Tx("Putting the app on the TV. Keep the TV on…", "ایپ ٹی وی پر لگ رہی ہے۔ ٹی وی آن رہنے دیں…")
    val protect = Tx("Turning on protection…", "پروٹیکشن آن ہو رہی ہے…")

    val notFound = Tx(
        "No TV was found. Check that the phone and TV are on the same Wi-Fi and that debugging is on in the TV's Developer options. If it is still not found, type the TV's address below (TV Settings → Network → IP address).",
        "کوئی ٹی وی نہیں ملا۔ دیکھیں کہ فون اور ٹی وی ایک ہی وائی فائی پر ہیں اور ٹی وی کے ڈیولپر آپشنز میں debugging آن ہے۔ پھر بھی نہ ملے تو نیچے ٹی وی کا ایڈریس لکھیں (ٹی وی سیٹنگز ← نیٹ ورک ← IP address)۔"
    )
    val several = Tx("More than one TV was found. Tap the one you are selling:", "ایک سے زیادہ ٹی وی ملے ہیں۔ جو ٹی وی بیچ رہے ہیں اس پر دبائیں:")
    val unreachable = Tx(
        "This TV did not answer. Its network debugging may be off, or this TV may not allow setup over Wi-Fi.",
        "اس ٹی وی نے جواب نہیں دیا۔ ہو سکتا ہے اس کی نیٹ ورک debugging بند ہو، یا یہ ٹی وی وائی فائی سے سیٹ اپ کی اجازت نہ دیتا ہو۔"
    )
    val notApproved = Tx("Nobody pressed OK on the TV in time. Tap the button again and press OK on the TV.", "ٹی وی پر وقت پر OK نہیں دبایا گیا۔ بٹن دوبارہ دبائیں اور ٹی وی پر OK دبائیں۔")
    val noLink = Tx("The TV app download is not saved in Lockbizz yet. Ask Lockbizz support to save it, then try again.", "لاک بِز میں ابھی ٹی وی ایپ کا ڈاؤن لوڈ محفوظ نہیں۔ لاک بِز سپورٹ سے کہیں کہ محفوظ کریں، پھر دوبارہ کوشش کریں۔")
    val downloadFailed = Tx("Could not download the TV app. Check this phone's internet, then try again.", "ٹی وی ایپ ڈاؤن لوڈ نہیں ہو سکی۔ اس فون کا انٹرنیٹ چیک کریں، پھر دوبارہ کوشش کریں۔")
    val wrongFile = Tx("The downloaded file is not the official Lockbizz TV app, so it was NOT installed. Tell Lockbizz support.", "ڈاؤن لوڈ ہونے والی فائل لاک بِز ٹی وی کی اصل ایپ نہیں ہے، اس لیے نہیں لگائی گئی۔ لاک بِز سپورٹ کو بتائیں۔")
    val installFailed = Tx("The TV did not accept the app. Nothing was installed and protection is NOT on. Send this message to Lockbizz support:", "ٹی وی نے ایپ قبول نہیں کی۔ ایپ نہیں لگی اور پروٹیکشن آن نہیں ہوئی۔ یہ پیغام لاک بِز سپورٹ کو بھیجیں:")
    val error = Tx("Something went wrong and protection is NOT on. Send this message to Lockbizz support:", "کوئی مسئلہ ہوا اور پروٹیکشن آن نہیں ہوئی۔ یہ پیغام لاک بِز سپورٹ کو بھیجیں:")
    val installed = Tx("The Lockbizz TV app was installed on this TV.", "لاک بِز ٹی وی ایپ اس ٹی وی پر لگا دی گئی ہے۔")
    val next = Tx("Now type the binding code from the Lockbizz website on the TV with the remote.", "اب لاک بِز ویب سائٹ سے بائنڈنگ کوڈ ریموٹ کے ذریعے ٹی وی پر لکھیں۔")
    val tv = Tx("TV:", "ٹی وی:")

    fun result(r: TvResult): Tx = when (r) {
        TvResult.ACTIVATED -> Tx("Done. TV protection is on and the customer cannot remove the app.", "ہو گیا۔ ٹی وی پروٹیکشن آن ہے اور گاہک ایپ نہیں ہٹا سکتا۔")
        TvResult.ALREADY_ACTIVE -> Tx("TV protection was already on. Nothing more to do.", "ٹی وی پروٹیکشن پہلے سے آن ہے۔ مزید کچھ کرنے کی ضرورت نہیں۔")
        TvResult.APP_MISSING -> Tx("The Lockbizz TV app is not on this TV. Tap the button again.", "اس ٹی وی پر لاک بِز ٹی وی ایپ نہیں ہے۔ بٹن دوبارہ دبائیں۔")
        TvResult.ACCOUNTS -> Tx("The app is on the TV, but protection is NOT on yet. Remove the Google account from the TV (Settings → Accounts), tap the button again, then sign back in.", "ایپ ٹی وی پر لگ گئی ہے، مگر پروٹیکشن ابھی آن نہیں۔ ٹی وی سے گوگل اکاؤنٹ ہٹائیں (سیٹنگز ← اکاؤنٹس)، بٹن دوبارہ دبائیں، پھر اکاؤنٹ واپس لگا لیں۔")
        TvResult.USERS -> Tx("Protection is NOT on. This TV has more than one user profile. Remove the extra profiles in TV settings, then tap again.", "پروٹیکشن آن نہیں ہوئی۔ اس ٹی وی میں ایک سے زیادہ یوزر پروفائل ہیں۔ اضافی پروفائل ہٹائیں، پھر دوبارہ دبائیں۔")
        TvResult.OTHER_OWNER -> Tx("Protection is NOT on. Another management app already controls this TV. It needs a factory reset before Lockbizz can protect it.", "پروٹیکشن آن نہیں ہوئی۔ اس ٹی وی پر پہلے سے کوئی اور مینجمنٹ ایپ لگی ہے۔ لاک بِز لگانے سے پہلے ٹی وی کو فیکٹری ری سیٹ کرنا ہوگا۔")
        TvResult.UNSUPPORTED -> Tx("This TV model does not support app protection, so the customer could remove the app. Do not sell it on installments with Lockbizz.", "یہ ٹی وی ماڈل ایپ پروٹیکشن کو سپورٹ نہیں کرتا، اس لیے گاہک ایپ ہٹا سکتا ہے۔ اسے لاک بِز کے ساتھ قسطوں پر نہ بیچیں۔")
        TvResult.FAILED -> Tx("The TV refused. Protection is NOT on. Send this message to Lockbizz support:", "ٹی وی نے انکار کر دیا۔ پروٹیکشن آن نہیں ہوئی۔ یہ پیغام لاک بِز سپورٹ کو بھیجیں:")
    }
}
