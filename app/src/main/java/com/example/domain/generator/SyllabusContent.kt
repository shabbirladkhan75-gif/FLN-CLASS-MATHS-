package com.example.domain.generator

import com.example.domain.model.GradeLevel
import com.example.domain.model.LessonExample
import com.example.domain.model.MathTopic
import com.example.domain.model.TopicLesson
import com.example.domain.model.VisualKind
import com.example.domain.model.VisualSpec

object SyllabusContent {

    fun lessonFor(topic: MathTopic, grade: GradeLevel): TopicLesson = when (topic) {
        MathTopic.COUNTING -> TopicLesson(
            topic = topic,
            introUrdu = "گنتی ریاضی کی پہلی سیڑھی ہے۔ ${grade.urduTitle} میں ہم 1 سے ${grade.maxCounting} تک اعداد پڑھنا، لکھنا، الٹی گنتی، طاق/جفت اور الفاظ میں لکھنا سیکھتے ہیں۔",
            keyPointsUrdu = listOf(
                "سیدھی گنتی: ہر قدم پر 1 بڑھانا جیسے 10، 11، 12۔",
                "الٹی گنتی: ہر قدم پر 1 کم کرنا جیسے 20، 19، 18۔",
                "چھلانگ والی گنتی: 2، 3، 4، 5، 10، 20، 50 اور 100 کے وقفے سے۔",
                "جفت اعداد (Even): 0، 2، 4، 6، 8 پر ختم ہوتے ہیں۔",
                "طاق اعداد (Odd): 1، 3، 5، 7، 9 پر ختم ہوتے ہیں۔",
                "مقامی قیمت (Place Value): اکائی، دہائی، سینکڑہ، ہزار۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: طاق اور جفت کی پہچان",
                    problemUrdu = "کیا عدد 47 طاق ہے یا جفت؟",
                    stepsUrdu = listOf(
                        "عدد کے آخری ہندسے (اکائی) کو دیکھیں: یہاں 7 ہے۔",
                        "7 کو 2 سے تقسیم کریں تو 1 باقی بچتا ہے۔",
                        "اس لیے 47 طاق عدد ہے۔"
                    ),
                    answerUrdu = "47 طاق عدد ہے"
                ),
                LessonExample(
                    titleUrdu = "مثال 2: عدد کو الفاظ میں لکھنا",
                    problemUrdu = "345 کو اردو الفاظ میں کیسے لکھیں؟",
                    stepsUrdu = listOf(
                        "3 سینکڑہ = تین سو",
                        "4 دہائی اور 5 اکائی = پینتالیس",
                        "دونوں کو ملا کر پڑھیں۔"
                    ),
                    answerUrdu = "تین سو پینتالیس"
                )
            ),
            activityUrdu = "عملی سرگرمی: جماعت میں کنکریاں یا لکڑی کی تیلیاں 10، 10 کے بنڈل بنا کر گنیں اور اگلا، پچھلا اور درمیان والا عدد بتائیں۔"
        )

        MathTopic.TABLES -> TopicLesson(
            topic = topic,
            introUrdu = "پہاڑے دراصل بار بار جمع کرنے کا تیز طریقہ ہیں۔ ${grade.urduTitle} کے لیے 2 سے ${grade.maxTable} تک پہاڑوں پر مکمل عبور ہدف ہے۔",
            keyPointsUrdu = listOf(
                "ضرب کا مطلب برابر گروپوں کا مجموعہ ہے: 4 × 3 = 3 + 3 + 3 + 3 = 12",
                "ترتیب بدلنے سے جواب نہیں بدلتا: 6 × 7 = 7 × 6 = 42",
                "پہاڑے تقسیم میں بھی مدد دیتے ہیں: اگر 8 × 5 = 40 تو 40 ÷ 5 = 8",
                "ہر روز 1 یا 2 پہاڑے سیدھے، الٹے اور خالی جگہ کی صورت میں دہرائیں۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: پہاڑے سے ضرب اور تقسیم",
                    problemUrdu = "اگر 7 × 6 = 42 ہو تو 42 ÷ 7 کیا ہوگا؟",
                    stepsUrdu = listOf(
                        "7 کا پہاڑہ 42 آنے تک پڑھیں۔",
                        "7 چھکے 42 ہوتے ہیں۔",
                        "لہٰذا 42 کو 7 برابر حصوں میں بانٹیں تو ہر حصے میں 6 آئیں گے۔"
                    ),
                    answerUrdu = "6"
                ),
                LessonExample(
                    titleUrdu = "مثال 2: الٹا سوال",
                    problemUrdu = "9 × [ ؟ ] = 63",
                    stepsUrdu = listOf(
                        "9 کا پہاڑہ پڑھیں: 9×5=45، 9×6=54، 9×7=63۔",
                        "خالی جگہ میں 7 آئے گا۔"
                    ),
                    answerUrdu = "7"
                )
            ),
            activityUrdu = "عملی سرگرمی: جوڑے بنائیں، ایک طالب علم پہاڑے کا الٹا سوال پوچھے جیسے 'آٹھ پانچ کتنے؟' اور دوسرا 3 سیکنڈ میں جواب دے۔"
        )

        MathTopic.OPERATIONS -> TopicLesson(
            topic = topic,
            introUrdu = "جمع، تفریق، ضرب اور تقسیم ریاضی کے چار بنیادی ستون ہیں۔ ${grade.urduTitle} میں ہم ${grade.addMaxDigits} ہندسوں تک جمع/تفریق اور عملی ضرب/تقسیم سیکھتے ہیں۔",
            keyPointsUrdu = listOf(
                "جمع (+): چیزوں کو ملانا۔ اگر اکائی کا جوڑ 10 یا زیادہ ہو تو دہائی کا 'حاصل' (Carry) اگلے کالم میں لے جائیں۔",
                "تفریق (−): کم کرنا یا فرق معلوم کرنا۔ اگر اوپر کا ہندسہ چھوٹا ہو تو برابر والے سے 1 'ادھار' (Borrow) لیں۔",
                "ضرب (×): تیز جمع۔ ہمیشہ اکائی کی طرف سے ضرب شروع کریں۔",
                "تقسیم (÷): برابر تقسیم۔ مقسوم = (مقسوم علیہ × خارج قسمت) + باقی۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: حاصل والی جمع",
                    problemUrdu = "278 + 156 = ؟",
                    stepsUrdu = listOf(
                        "اکائی: 8 + 6 = 14 → 4 لکھیں، 1 حاصل۔",
                        "دہائی: 7 + 5 + 1 (حاصل) = 13 → 3 لکھیں، 1 حاصل۔",
                        "سینکڑہ: 2 + 1 + 1 (حاصل) = 4۔"
                    ),
                    answerUrdu = "434"
                ),
                LessonExample(
                    titleUrdu = "مثال 2: باقی کے ساتھ تقسیم",
                    problemUrdu = "29 ÷ 4 = ؟",
                    stepsUrdu = listOf(
                        "4 کا پہاڑہ پڑھیں: 4 × 7 = 28۔",
                        "29 میں سے 28 گھٹائیں: 29 − 28 = 1 باقی۔",
                        "خارج قسمت 7 اور باقی 1 ہے۔"
                    ),
                    answerUrdu = "خارج قسمت = 7، باقی = 1"
                )
            ),
            activityUrdu = "عملی سرگرمی: کاغذ پر کالم بنائیں (سینکڑہ، دہائی، اکائی) اور ہر قدم کو رنگین پنسل سے حاصل یا ادھار دکھاتے ہوئے حل کریں۔"
        )

        MathTopic.FRACTIONS_DECIMALS -> TopicLesson(
            topic = topic,
            introUrdu = "جب کسی پوری چیز کو برابر حصوں میں بانٹا جائے تو ہر حصہ 'کسر' کہلاتا ہے۔ اعشاریہ (.) اسی کا دہائی والا روپ ہے۔",
            keyPointsUrdu = listOf(
                "کسر میں اوپر والا عدد 'شمار کنندہ' (Numerator) اور نیچے والا 'نسب نما' (Denominator) کہلاتا ہے۔",
                "1/2 = نصف (آدھا)، 1/3 = تہائی، 1/4 = چوتھائی۔",
                "یکساں نسب نما والی کسروں میں جس کا شمار کنندہ بڑا ہو وہ بڑی ہوتی ہے۔",
                "اعشاریہ میں نقطے کے دائیں پہلا مقام دہواں (0.1) اور دوسرا سوواں (0.01) ہوتا ہے۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: کسر کی پہچان",
                    problemUrdu = "رنگین حصہ کون سی کسر دکھاتا ہے؟",
                    stepsUrdu = listOf(
                        "کل برابر حصے گنیں: 4 حصے۔",
                        "رنگے ہوئے حصے گنیں: 3 حصے۔",
                        "کسر = رنگین حصے / کل حصے = 3/4۔"
                    ),
                    answerUrdu = "3/4 (تین چوتھائی)",
                    visual = VisualSpec(VisualKind.FRACTION_BAR, numerator = 3, denominator = 4)
                ),
                LessonExample(
                    titleUrdu = "مثال 2: اعشاریہ کی جمع",
                    problemUrdu = "2.5 + 1.3 = ؟",
                    stepsUrdu = listOf(
                        "اعشاریہ کے نیچے اعشاریہ رکھیں۔",
                        "دائیں طرف: 5 + 3 = 8۔",
                        "بائیں طرف: 2 + 1 = 3۔"
                    ),
                    answerUrdu = "3.8"
                )
            ),
            activityUrdu = "عملی سرگرمی: ایک روٹی یا گول کاغذ کو موڑ کر 2 برابر حصے (نصف)، پھر 4 برابر حصے (چوتھائی) بنا کر دکھائیں۔"
        )

        MathTopic.MEASUREMENT -> TopicLesson(
            topic = topic,
            introUrdu = "چیزوں کی لمبائی، وزن اور پانی کی گنجائش معلوم کرنے کو پیمائش کہتے ہیں۔",
            keyPointsUrdu = listOf(
                "لمبائی: 1 سینٹی میٹر = 10 ملی میٹر، 1 میٹر = 100 سینٹی میٹر، 1 کلومیٹر = 1000 میٹر۔",
                "وزن: 1 کلوگرام = 1000 گرام، آدھا کلو = 500 گرام۔",
                "گنجائش: 1 لیٹر = 1000 ملی لیٹر، آدھا لیٹر = 500 ملی لیٹر۔",
                "بڑی اکائی کو چھوٹی میں بدلنے کے لیے ضرب اور چھوٹی کو بڑی میں بدلنے کے لیے تقسیم کریں۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: میٹر کو سینٹی میٹر میں بدلنا",
                    problemUrdu = "3 میٹر کتنے سینٹی میٹر ہوتے ہیں؟",
                    stepsUrdu = listOf(
                        "ہم جانتے ہیں کہ 1 میٹر = 100 سینٹی میٹر۔",
                        "3 × 100 = 300۔"
                    ),
                    answerUrdu = "300 سینٹی میٹر"
                ),
                LessonExample(
                    titleUrdu = "مثال 2: وزن کی تبدیلی",
                    problemUrdu = "2500 گرام کتنے کلوگرام ہوتے ہیں؟",
                    stepsUrdu = listOf(
                        "1000 گرام = 1 کلوگرام۔",
                        "2500 ÷ 1000 = 2.5 کلوگرام (دو کلو اور 500 گرام)۔"
                    ),
                    answerUrdu = "2.5 کلوگرام"
                )
            ),
            activityUrdu = "عملی سرگرمی: اسکیل (Ruler) سے اپنی کتاب، کاپی اور پنسل کی لمبائی سینٹی میٹر اور ملی میٹر میں ناپیں۔"
        )

        MathTopic.TIME_CALENDAR -> TopicLesson(
            topic = topic,
            introUrdu = "وقت کی پابندی کامیابی کی کنجی ہے۔ اس سبق میں ہم گھڑی دیکھنا، دن مہینے اور 12/24 گھنٹے کا نظام سیکھتے ہیں۔",
            keyPointsUrdu = listOf(
                "گھڑی میں چھوٹی سوئی گھنٹے اور بڑی سوئی منٹ بتاتی ہے۔",
                "1 گھنٹہ = 60 منٹ، 1 منٹ = 60 سیکنڈ، 1 دن = 24 گھنٹے۔",
                "1 ہفتہ = 7 دن، 1 سال = 12 مہینے = 365 دن (لیپ سال میں 366 دن)۔",
                "24 گھنٹے کے نظام میں دوپہر 1 بجے کو 13:00 لکھتے ہیں۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: گھڑی پڑھنا",
                    problemUrdu = "تصویر میں گھڑی پر کیا وقت ہو رہا ہے؟",
                    stepsUrdu = listOf(
                        "چھوٹی سوئی 3 اور 4 کے بیچ میں ہے (3 بجے گزر چکے)۔",
                        "بڑی سوئی 6 پر ہے: 6 × 5 = 30 منٹ۔",
                        "وقت: 3 بج کر 30 منٹ (ساڑھے تین)۔"
                    ),
                    answerUrdu = "3:30",
                    visual = VisualSpec(VisualKind.CLOCK, hour = 3, minute = 30)
                ),
                LessonExample(
                    titleUrdu = "مثال 2: 24 گھنٹے کی تبدیلی",
                    problemUrdu = "شام 5:00 بجے 24 گھنٹے والی گھڑی پر کیا وقت ہوگا؟",
                    stepsUrdu = listOf(
                        "دوپہر 12 بجے کے بعد گھنٹے میں 12 جمع کر دیں۔",
                        "5 + 12 = 17۔"
                    ),
                    answerUrdu = "17:00"
                )
            ),
            activityUrdu = "عملی سرگرمی: اسکول آنے، دوپہر کے کھانے اور سونے کا وقت 12 گھنٹے اور 24 گھنٹے دونوں طریقوں سے لکھیں۔"
        )

        MathTopic.MONEY -> TopicLesson(
            topic = topic,
            introUrdu = "روزانہ بازار میں خریداری اور لین دین کے لیے روپے اور پیسوں کا درست حساب آنا بے حد ضروری ہے۔",
            keyPointsUrdu = listOf(
                "1 روپیہ = 100 پیسے۔",
                "نوٹ اور سکے: 1، 2، 5، 10، 20، 50، 100، 200، 500۔",
                "کل قیمت معلوم کرنے کے لیے اشیاء کی قیمتیں جمع کریں۔",
                "بقایا رقم = دی گئی رقم − کل قیمت۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: نوٹوں کا جوڑ",
                    problemUrdu = "تصویر میں کل کتنے روپے ہیں؟",
                    stepsUrdu = listOf(
                        "50 + 20 = 70 روپے۔",
                        "70 + 10 = 80 روپے۔",
                        "80 + 5 = 85 روپے۔"
                    ),
                    answerUrdu = "85 روپے",
                    visual = VisualSpec(VisualKind.MONEY_NOTES, moneyAmounts = listOf(50, 20, 10, 5))
                ),
                LessonExample(
                    titleUrdu = "مثال 2: بقایا رقم",
                    problemUrdu = "آپ نے 100 روپے کا نوٹ دے کر 65 روپے کی کتاب خریدی۔ کتنے روپے واپس ملیں گے؟",
                    stepsUrdu = listOf(
                        "بقایا = دی گئی رقم − قیمت۔",
                        "100 − 65 = 35۔"
                    ),
                    answerUrdu = "35 روپے واپس ملیں گے"
                )
            ),
            activityUrdu = "عملی سرگرمی: جماعت میں کاغذی نوٹ بنا کر 'چھوٹی دکان' لگائیں اور باری باری دکاندار اور گاہک بنیں۔"
        )

        MathTopic.GEOMETRY -> TopicLesson(
            topic = topic,
            introUrdu = "ہماری ارد گرد کی ہر چیز کسی نہ کسی شکل میں ہے۔ جیومیٹری میں ہم 2D اور 3D اشکال، زاویوں، محیط اور رقبے کو سمجھتے ہیں۔",
            keyPointsUrdu = listOf(
                "2D شکلیں: مربع (4 برابر ضلعے)، مستطیل (مقابل ضلعے برابر)، مثلث (3 ضلعے)، دائرہ (گول، کوئی کونا نہیں)۔",
                "3D ٹھوس شکلیں: مکعب (Cube)، مستطیل نما ٹھوس (Cuboid)، مخروط (Cone)، استوانہ (Cylinder)، کرہ (Sphere)۔",
                "زاویے: حادہ (<90°)، قائمہ (=90°)، منفرجہ (>90° اور <180°)۔",
                "مربع کا محیط = 4 × ضلع، رقبہ = ضلع × ضلع۔ مستطیل کا محیط = 2×(لمبائی + چوڑائی)، رقبہ = لمبائی × چوڑائی۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: مستطیل کا محیط اور رقبہ",
                    problemUrdu = "ایک مستطیل کی لمبائی 8 cm اور چوڑائی 5 cm ہے۔ محیط اور رقبہ نکالیں۔",
                    stepsUrdu = listOf(
                        "محیط = 2 × (8 + 5) = 2 × 13 = 26 cm۔",
                        "رقبہ = لمبائی × چوڑائی = 8 × 5 = 40 مربع cm۔"
                    ),
                    answerUrdu = "محیط 26 cm، رقبہ 40 cm²",
                    visual = VisualSpec(VisualKind.GEOMETRY_SHAPE, shapeName = "rectangle")
                ),
                LessonExample(
                    titleUrdu = "مثال 2: 3D ٹھوس شکل کی پہچان",
                    problemUrdu = "آئس کریم کون اور لڈو کا پانسہ کس شکل کے ہوتے ہیں؟",
                    stepsUrdu = listOf(
                        "آئس کریم کون → مخروط (Cone)۔",
                        "لڈو کا پانسہ (Dice) → مکعب (Cube)۔"
                    ),
                    answerUrdu = "مخروط اور مکعب",
                    visual = VisualSpec(VisualKind.GEOMETRY_SHAPE, shapeName = "cone")
                )
            ),
            activityUrdu = "عملی سرگرمی: جماعت میں موجود دروازہ، تختہ سیاہ، چاک، پانی کی بوتل اور گیند کو دیکھ کر ان کی 2D/3D شکل کا نام بتائیں۔"
        )

        MathTopic.WORD_PROBLEMS -> TopicLesson(
            topic = topic,
            introUrdu = "لفظی مسائل ہمیں سکھاتے ہیں کہ ریاضی کو روزمرہ زندگی کی باتوں اور کہانیوں میں کیسے استعمال کریں۔",
            keyPointsUrdu = listOf(
                "مرحلہ 1: سوال کو دو بار آرام سے پڑھیں۔",
                "مرحلہ 2: معلوم چیزیں (Given) اور پوچھی گئی بات الگ لکھیں۔",
                "مرحلہ 3: اشارہ پہچانیں — 'کل / ملا کر' یعنی جمع، 'باقی / فرق' یعنی تفریق، 'ہر ایک میں' یعنی ضرب، 'برابر بانٹنا' یعنی تقسیم۔",
                "مرحلہ 4: حل کرنے کے بعد اکائی (روپے، بچے، میٹر) لکھ کر جواب چیک کریں۔"
            ),
            examples = listOf(
                LessonExample(
                    titleUrdu = "مثال 1: کتابوں اور پنسلوں کا حساب",
                    problemUrdu = "ایک ڈبے میں 12 پنسلیں ہیں۔ ایسے 6 ڈبوں میں کل کتنی پنسلیں ہوں گی؟",
                    stepsUrdu = listOf(
                        "1 ڈبے میں پنسلیں = 12۔",
                        "6 ڈبوں میں کل پنسلیں = 12 × 6۔",
                        "12 × 6 = 72 پنسلیں۔"
                    ),
                    answerUrdu = "72 پنسلیں"
                ),
                LessonExample(
                    titleUrdu = "مثال 2: برابر تقسیم",
                    problemUrdu = "45 آم 5 بچوں میں برابر بانٹے گئے۔ ہر بچے کو کتنے آم ملے؟",
                    stepsUrdu = listOf(
                        "کل آم = 45، بچے = 5۔",
                        "ہر بچے کا حصہ = 45 ÷ 5 = 9۔"
                    ),
                    answerUrdu = "9 آم"
                )
            ),
            activityUrdu = "عملی سرگرمی: ہر طالب علم اپنی دکان یا گھر کی زندگی سے ایک نیا لفظی سوال بنائے اور دوست سے حل کروائے۔"
        )
    }
}
