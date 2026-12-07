#!/usr/bin/env python3
"""Generate the Mera English AI speaking course PDF for Android bundling."""
from pathlib import Path
from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak, Table, TableStyle
import subprocess

OUT = Path("assets/speaking_course.pdf")
OUT.parent.mkdir(parents=True, exist_ok=True)

# Install/use a Devanagari font on GitHub's Ubuntu runner.
font = Path("/usr/share/fonts/truetype/noto/NotoSansDevanagari-Regular.ttf")
if font.exists():
    pdfmetrics.registerFont(TTFont("Hindi", str(font)))
    face = "Hindi"
else:
    face = "Helvetica"

styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name="CourseTitle", fontName=face, fontSize=22, leading=29, alignment=1, textColor=colors.HexColor("#17365D"), spaceAfter=14))
styles.add(ParagraphStyle(name="CourseHead", fontName=face, fontSize=15, leading=21, textColor=colors.HexColor("#17365D"), spaceAfter=8))
styles.add(ParagraphStyle(name="CourseSub", fontName=face, fontSize=10.5, leading=15, textColor=colors.HexColor("#24527A"), spaceBefore=5, spaceAfter=4))
styles.add(ParagraphStyle(name="CourseBody", fontName=face, fontSize=8.8, leading=13, spaceAfter=4))
styles.add(ParagraphStyle(name="CourseSmall", fontName=face, fontSize=7.8, leading=11))
def P(text, style="CourseBody"):
    return Paragraph(text, styles[style])

lessons = [
("अपना परिचय","Introducing Yourself",["My name is ____. — मेरा नाम ____ है।","I live in ____. — मैं ____ में रहता/रहती हूँ।","I work as a ____. — मैं ____ के रूप में काम करता/करती हूँ।","I am learning English. — मैं अंग्रेज़ी सीख रहा/रही हूँ।","I want to speak confidently. — मैं आत्मविश्वास से बोलना चाहता/चाहती हूँ।"],["What is your name?","Where do you live?","What do you do?","What are your hobbies?"]),
("अभिवादन","Greetings and Politeness",["Good morning. — सुप्रभात।","How are you? — आप कैसे हैं?","Nice to meet you. — आपसे मिलकर अच्छा लगा।","Thank you for your help. — आपकी मदद के लिए धन्यवाद।","I am sorry for the delay. — देरी के लिए मुझे खेद है।"],["How do you greet a teacher?","How do you thank someone?","How do you politely interrupt?"]),
("दिनचर्या","Daily Routine",["I wake up early. — मैं जल्दी उठता/उठती हूँ।","I have breakfast at seven. — मैं सात बजे नाश्ता करता/करती हूँ।","I go to work. — मैं काम पर जाता/जाती हूँ।","I return home in the evening. — मैं शाम को घर लौटता/लौटती हूँ।","I go to bed at ten. — मैं दस बजे सोने जाता/जाती हूँ।"],["What time do you wake up?","What do you do after breakfast?","When do you return home?"]),
("परिवार","Family",["There are four people in my family. — मेरे परिवार में चार लोग हैं।","My children go to school. — मेरे बच्चे स्कूल जाते हैं।","We eat dinner together. — हम साथ रात का खाना खाते हैं।","I care about my family. — मैं अपने परिवार की परवाह करता/करती हूँ।","We help each other. — हम एक-दूसरे की मदद करते हैं।"],["How many people are in your family?","Who cooks at home?","What do you do together?"]),
("घर","Home",["The keys are on the table. — चाबियाँ मेज़ पर हैं।","Please open the window. — कृपया खिड़की खोलिए।","The room is clean. — कमरा साफ़ है।","I am washing the dishes. — मैं बर्तन धो रहा/रही हूँ।","I will do it later. — मैं इसे बाद में करूँगा/करूँगी।"],["Where is your phone?","What are you doing now?","Which room do you like?"]),
("प्रश्न पूछना","Asking Questions",["What do you need? — आपको क्या चाहिए?","Where are you going? — आप कहाँ जा रहे हैं?","When will you come? — आप कब आएँगे?","Why are you late? — आप देर से क्यों हैं?","How does it work? — यह कैसे काम करता है?"],["Make a question with What.","Make a question with Where.","Ask for a reason politely."]),
("Present Simple","Habits and Facts",["I work every day. — मैं हर दिन काम करता/करती हूँ।","She speaks English. — वह अंग्रेज़ी बोलती है।","They play cricket. — वे क्रिकेट खेलते हैं।","He does not drive. — वह गाड़ी नहीं चलाता।","Do you like tea? — क्या आपको चाय पसंद है?"],["Tell five daily habits.","Make three negative sentences.","Ask five yes/no questions."]),
("Present Continuous","Actions Happening Now",["I am reading now. — मैं अभी पढ़ रहा/रही हूँ।","She is cooking. — वह खाना बना रही है।","They are playing outside. — वे बाहर खेल रहे हैं।","Are you listening? — क्या आप सुन रहे हैं?","He is not sleeping. — वह सो नहीं रहा है।"],["Describe what people are doing.","Ask what someone is doing.","Make five am/is/are sentences."]),
("Past Simple","Talking About Yesterday",["I visited my friend. — मैं अपने मित्र से मिलने गया/गई।","She cooked dinner. — उसने रात का खाना बनाया।","We watched a film. — हमने फ़िल्म देखी।","Did you call me? — क्या आपने मुझे फोन किया?","I did not understand. — मैं नहीं समझा/समझी।"],["What did you do yesterday?","Tell a past event in six sentences.","Make three Did-questions."]),
("Future","Plans and Predictions",["I will call you tomorrow. — मैं आपको कल फोन करूँगा/करूँगी।","We will meet next week. — हम अगले सप्ताह मिलेंगे।","She is going to study. — वह पढ़ने वाली है।","Will you join us? — क्या आप हमारे साथ जुड़ेंगे?","I will not be late. — मैं देर नहीं करूँगा/करूँगी।"],["Tell five plans.","Ask about a future plan.","Say what you will do tomorrow."]),
("समय और तारीख","Time and Dates",["It is half past seven. — साढ़े सात बजे हैं।","The meeting starts at eleven. — बैठक ग्यारह बजे शुरू होती है।","Today is Monday. — आज सोमवार है।","My appointment is tomorrow. — मेरी मुलाकात कल है।","It takes twenty minutes. — इसमें बीस मिनट लगते हैं।"],["Say today's date.","Tell your work schedule.","Ask when a bus leaves."]),
("खरीदारी","Shopping",["How much does this cost? — यह कितने का है?","Do you have a smaller size? — क्या छोटा साइज़ है?","Can I see another colour? — क्या दूसरा रंग देख सकता/सकती हूँ?","Please give me a receipt. — कृपया रसीद दीजिए।","It is too expensive. — यह बहुत महँगा है।"],["Ask for a discount.","Ask for another size.","Act as customer and shopkeeper."]),
("रेस्टोरेंट","Restaurant English",["May I see the menu? — क्या मैं मेन्यू देख सकता/सकती हूँ?","I would like some water. — मुझे थोड़ा पानी चाहिए।","Please make it less spicy. — कृपया कम मसालेदार बनाइए।","This food is delicious. — यह खाना स्वादिष्ट है।","Could we have the bill? — क्या बिल मिल सकता है?"],["Order a meal.","Explain a food preference.","Ask for the bill politely."]),
("यात्रा और रास्ता","Travel and Directions",["Go straight ahead. — सीधे आगे जाइए।","Turn left at the signal. — सिग्नल पर बाएँ मुड़िए।","Is it far from here? — क्या यह यहाँ से दूर है?","I have booked a room. — मैंने कमरा बुक किया है।","What time does the train leave? — ट्रेन कितने बजे रवाना होती है?"],["Ask for directions.","Explain a route to a visitor.","Ask about a train time."]),
("फोन","Telephone English",["May I speak to Mr Sharma? — क्या मेरी बात श्री शर्मा से हो सकती है?","Who is calling, please? — कृपया कौन बोल रहे हैं?","Please hold for a moment. — कृपया एक क्षण रुकिए।","The line is not clear. — आवाज़ साफ़ नहीं है।","I will call you back. — मैं आपको वापस फोन करूँगा/करूँगी।"],["Leave a message.","Ask someone to repeat.","Make a phone appointment."]),
("कार्यालय","Office English",["I have completed the report. — मैंने रिपोर्ट पूरी कर ली है।","Please check this document. — कृपया दस्तावेज़ जाँचिए।","I need some more time. — मुझे थोड़ा और समय चाहिए।","The meeting is postponed. — बैठक स्थगित है।","I will email the details. — मैं ईमेल से विवरण भेजूँगा/भेजूँगी।"],["Give a work update.","Ask for clarification.","Explain a delay politely."]),
("ग्राहक सेवा","Customer Service",["How may I help you? — मैं आपकी कैसे मदद कर सकता/सकती हूँ?","I understand your concern. — मैं आपकी चिंता समझता/समझती हूँ।","Let me check that for you. — मैं आपके लिए जाँचता/जाँचती हूँ।","Thank you for waiting. — प्रतीक्षा करने के लिए धन्यवाद।","I apologise for the inconvenience. — असुविधा के लिए खेद है।"],["Respond to a complaint.","Offer a solution.","Ask the customer to wait."]),
("नौकरी का इंटरव्यू","Job Interview",["Tell me about yourself. — अपने बारे में बताइए।","I have experience in accounting. — मुझे अकाउंटिंग का अनुभव है।","I work well in a team. — मैं टीम में अच्छा काम करता/करती हूँ।","I am willing to learn. — मैं सीखने के लिए तैयार हूँ।","I can join next week. — मैं अगले सप्ताह काम शुरू कर सकता/सकती हूँ।"],["Give a one-minute introduction.","Describe your strengths.","Explain why you want a job."]),
("राय और चर्चा","Opinions",["In my opinion, this is useful. — मेरी राय में यह उपयोगी है।","I agree with you. — मैं आपसे सहमत हूँ।","I see your point. — मैं आपकी बात समझता/समझती हूँ।","I am not sure about that. — मुझे इस बारे में निश्चित नहीं है।","Could you give an example? — क्या आप उदाहरण दे सकते हैं?"],["Give an opinion about education.","Agree politely.","Disagree respectfully."]),
("कहानी","Storytelling",["First, I reached the station. — सबसे पहले मैं स्टेशन पहुँचा/पहुँची।","Then, I met my friend. — फिर मैं अपने मित्र से मिला/मिली।","After that, we had lunch. — उसके बाद हमने खाना खाया।","Suddenly, it started raining. — अचानक बारिश शुरू हो गई।","Finally, I returned home. — अंत में मैं घर लौट आया/आई।"],["Tell a memorable day.","Use First, Then and Finally.","Speak for ninety seconds."]),
("उच्चारण","Pronunciation",["Speak slowly and clearly. — धीरे और साफ़ बोलें।","Listen and repeat. — सुनें और दोहराएँ।","Pause between phrases. — वाक्यांशों के बीच रुकें।","Record your voice. — अपनी आवाज़ रिकॉर्ड करें।","Practise difficult words. — कठिन शब्दों का अभ्यास करें।"],["Read a paragraph aloud.","Record and review.","Repeat a sentence three times."]),
("Listening","Listening Skills",["Could you say that again? — क्या आप फिर कह सकते हैं?","Do you mean tomorrow? — क्या आपका मतलब कल है?","Let me make sure I understood. — मैं पुष्टि कर लूँ कि सही समझा।","I heard the time as nine. — मैंने समय नौ बजे सुना।","Thank you for explaining. — समझाने के लिए धन्यवाद।"],["Listen for names and numbers.","Ask for repetition.","Summarise what you heard."]),
("Modal Verbs","Can, Could, Should, Must",["I can help you. — मैं आपकी मदद कर सकता/सकती हूँ।","Could you open the door? — क्या आप दरवाज़ा खोल सकते हैं?","You should practise daily. — आपको रोज़ अभ्यास करना चाहिए।","We must follow the rules. — हमें नियम मानने चाहिए।","May I come in? — क्या मैं अंदर आ सकता/सकती हूँ?"],["Ask for help politely.","Give advice.","Say what is necessary."]),
("Prepositions","In, On, At, To, From",["I live in Agra. — मैं आगरा में रहता/रहती हूँ।","The meeting is on Monday. — बैठक सोमवार को है।","I wake up at six. — मैं छह बजे उठता/उठती हूँ।","I go to the office. — मैं कार्यालय जाता/जाती हूँ।","I am from India. — मैं भारत से हूँ।"],["Make five In-sentences.","Make five On/At sentences.","Describe a journey using To/From."]),
("Articles","A, An and The",["I saw a dog. — मैंने एक कुत्ता देखा।","She ate an apple. — उसने एक सेब खाया।","The sun is bright. — सूरज चमक रहा है।","Please close the door. — कृपया दरवाज़ा बंद करें।","He is an honest man. — वह ईमानदार व्यक्ति है।"],["Choose A, An or The.","Describe objects in a room.","Make five original sentences."]),
("तुलना","Comparisons",["This bag is bigger. — यह बैग बड़ा है।","Today is better than yesterday. — आज कल से बेहतर है।","This road is wider. — यह सड़क चौड़ी है।","It is the best option. — यह सबसे अच्छा विकल्प है।","My town is quieter. — मेरा शहर अधिक शांत है।"],["Compare two cities.","Compare two products.","Use Better, Bigger and Best."]),
("सहायता","Getting Help",["I am not feeling well. — मेरी तबीयत ठीक नहीं है।","I need some help. — मुझे मदद चाहिए।","Where is the nearest pharmacy? — नज़दीकी दवा की दुकान कहाँ है?","I have an appointment. — मेरी अपॉइंटमेंट है।","Could you speak slowly? — क्या आप धीरे बोल सकते हैं?"],["Ask for help at a clinic.","Ask for directions.","Practise asking someone to repeat."]),
("ईमेल","Emails and Messages",["Dear Sir or Madam, — आदरणीय महोदय/महोदया,","I am writing to ask about the vacancy. — मैं रिक्त पद के बारे में पूछने के लिए लिख रहा/रही हूँ।","Please find the attached document. — कृपया संलग्न दस्तावेज़ देखें।","Thank you for your time. — आपके समय के लिए धन्यवाद।","I look forward to your reply. — मुझे आपके उत्तर की प्रतीक्षा है।"],["Write a job enquiry.","Write a short follow-up.","Read your message aloud."]),
("आत्मविश्वास","Confidence and Fluency",["I can improve with practice. — अभ्यास से मैं बेहतर हो सकता/सकती हूँ।","I will try again. — मैं फिर कोशिश करूँगा/करूँगी।","I can speak in simple sentences. — मैं सरल वाक्यों में बोल सकता/सकती हूँ।","Mistakes help me learn. — गलतियाँ मुझे सीखने में मदद करती हैं।","I am becoming more confident. — मेरा आत्मविश्वास बढ़ रहा है।"],["Speak for one minute.","Continue if you make a mistake.","Repeat a topic with more detail."]),
("अंतिम चुनौती","Final Speaking Challenge",["Introduce yourself. — अपना परिचय दें।","Describe your daily routine. — दिनचर्या बताएँ।","Tell a story from the past. — बीती घटना सुनाएँ।","Explain a future plan. — भविष्य की योजना बताएँ।","Give your opinion clearly. — अपनी राय स्पष्ट बताएँ।"],["Speak for two minutes.","Role-play an interview.","Record and assess your progress."])
]

story = [Spacer(1,28*mm), P("MERA ENGLISH AI","CourseTitle"), P("प्रोफेशनल ENGLISH SPEAKING COURSE","CourseTitle"),
         P("हिंदी माध्यम के विद्यार्थियों के लिए शुरुआती से आत्मविश्वासपूर्ण बातचीत तक","CourseBody"),
         Spacer(1,12*mm), P("30 पाठ • 90 अभ्यास अनुभाग • Grammar • रोज़मर्रा के संवाद • उच्चारण • Listening • Interview • Speaking Workbook"),
         Spacer(1,8*mm), P("रोज़ 30–40 मिनट अभ्यास करें। हर वाक्य ज़ोर से बोलें, अपनी आवाज़ रिकॉर्ड करें और सुधार दोहराएँ।"), PageBreak(),
         P("इस किताब का उपयोग कैसे करें","CourseHead"),
         P("हर पाठ को तीन चरणों में पढ़ें: पहले वाक्य और अर्थ समझें; फिर संवाद ज़ोर से बोलें; अंत में किताब बंद करके अपने शब्दों में उत्तर दें। अंग्रेज़ी बोलने के लिए नियमित बोलना आवश्यक है।"),
         P("30 दिन की अध्ययन योजना","CourseSub"),
         P("दिन 1–10: परिचय, अभिवादन, दिनचर्या, परिवार, प्रश्न और Present Tenses। दिन 11–20: Past, Future, खरीदारी, यात्रा, फोन, कार्यालय और इंटरव्यू। दिन 21–30: Pronunciation, Listening, Grammar revision और Final Speaking Challenge."),
         P("बोलने के पाँच नियम","CourseSub"),
         P("गलती से न डरें। छोटे वाक्यों से शुरू करें। स्पष्ट उच्चारण रखें। हर दिन एक मिनट बोलें। अपनी रिकॉर्डिंग सुनकर एक सुधार चुनें।"), PageBreak()]

for i,(hi,en,sentences,questions) in enumerate(lessons,1):
    story += [P(f"पाठ {i}: {hi}","CourseHead"),P(en,"CourseSub"),
              P("सीखने का लक्ष्य: वाक्य समझें, सही उच्चारण के साथ बोलें और अपनी स्थिति के अनुसार बदलें।")]
    rows=[[P("English sentence","CourseSmall"),P("Hindi meaning / practice","CourseSmall")]]
    for line in sentences:
        parts=line.split(" — ",1)
        rows.append([P(parts[0],"CourseSmall"),P(parts[1] if len(parts)>1 else "अपने शब्दों में अर्थ बताएँ","CourseSmall")])
    table=Table(rows,colWidths=[82*mm,82*mm],repeatRows=1)
    table.setStyle(TableStyle([("BACKGROUND",(0,0),(-1,0),colors.HexColor("#24476B")),("TEXTCOLOR",(0,0),(-1,0),colors.white),("GRID",(0,0),(-1,-1),0.35,colors.HexColor("#B7C6D6")),("VALIGN",(0,0),(-1,-1),"TOP"),("PADDING",(0,0),(-1,-1),5)]))
    story += [table,P("आज का बोलने का लक्ष्य","CourseSub")]
    for q in questions[:2]: story.append(P("• "+q))
    story += [P("पाँचों वाक्य तीन बार बोलें—धीरे, सामान्य गति से और बिना देखे।"),PageBreak(),
              P(f"पाठ {i}: संवाद और Grammar Practice","CourseHead"),
              P("व्यक्ति A प्रश्न पूछे और व्यक्ति B उत्तर दे। फिर भूमिकाएँ बदलें। उत्तर अपने वास्तविक अनुभव से जोड़ें।")]
    for q in questions:
        story += [P("प्रश्न: "+q),P("उत्तर: ______________________________________________________________")]
    story += [P("वाक्य बदलने का अभ्यास","CourseSub"),P("एक सकारात्मक वाक्य बनाएँ और उसे नकारात्मक तथा प्रश्नवाचक रूप में बदलें।"),
              P("Positive: _____________________________________________________________"),P("Negative: _____________________________________________________________"),
              P("Question: _____________________________________________________________"),P("30–60 सेकंड बोलें और रिकॉर्ड करें। कठिन शब्द तथा सुधार लिखें।"),PageBreak(),
              P(f"पाठ {i}: स्वतंत्र अभ्यास-पत्र","CourseHead"),
              P("1. इस पाठ के विषय पर अपने पाँच वाक्य लिखें।")]
    for _ in range(5): story.append(P("____________________________________________________________________________"))
    story += [P("2. Who? What? Where? When? Why? How? के आधार पर एक मिनट बोलें।"),
              P("3. तीन नए शब्द और उनसे अपने वाक्य लिखें।")]
    for _ in range(3): story.append(P("शब्द: __________________ अर्थ: __________________ वाक्य: ________________________"))
    story += [P("4. स्वयं जाँचें: स्पष्ट बोला □ पूरा वाक्य बोला □ बिना देखे बोला □"),
              P("अगले अभ्यास में सुधारने वाली एक बात: __________________________________________"),PageBreak()]

topics=["मेरा परिचय","मेरा परिवार","मेरी दिनचर्या","मेरा शहर","मेरा काम","मेरी पसंद","मेरा सप्ताहांत","कल की घटना","मेरी भविष्य की योजना","बाज़ार में बातचीत","रेस्टोरेंट में बातचीत","रास्ता पूछना","फोन पर संदेश","कार्यालय की बैठक","नौकरी का इंटरव्यू","ग्राहक की मदद","मेरी राय","एक यादगार यात्रा","मेरी सीखने की योजना","दो मिनट का भाषण"]
for i,topic in enumerate(topics,1):
    story += [P(f"अतिरिक्त अभ्यास-पत्र {i}: {topic}","CourseHead"),P("A. पाँच अंग्रेज़ी वाक्य लिखें और ज़ोर से पढ़ें।")]
    for _ in range(5): story.append(P("____________________________________________________________________________"))
    story += [P("B. बिना रुके 60 सेकंड बोलें। फिर 90 सेकंड तक विस्तार करें।"),
              P("C. कम-से-कम दो प्रश्न और दो जोड़ने वाले शब्द (and, but, because, so) इस्तेमाल करें।"),
              P("D. रिकॉर्डिंग से तीन सुधार लिखें।")]
    for _ in range(3): story.append(P("____________________________________________________________________________"))
    story += [P("E. नया शब्द: ___________________ नया वाक्य: ________________________________"),PageBreak()]

reference=[
("सामान्य गलतियाँ","I am agree → I agree. / He go → He goes. / She don't → She doesn't. / Did you went? → Did you go? / I discussed about it → I discussed it."),
("दैनिक 15 मिनट की दिनचर्या","3 मिनट पुराने वाक्य दोहराएँ; 4 मिनट नए वाक्य पढ़ें; 4 मिनट बिना देखे बोलें; 2 मिनट रिकॉर्डिंग सुनें; 2 मिनट एक गलती सुधारें।"),
("प्रश्न शब्द","What = क्या; Where = कहाँ; When = कब; Why = क्यों; Who = कौन; Which = कौन-सा; How = कैसे; How much = कितना; How many = कितने।"),
("Modal Verbs","Can क्षमता; Could विनम्र अनुरोध; Should सलाह; Must आवश्यकता या नियम; May अनुमति। Modal के बाद verb का base form आता है।"),
("Prepositions","in: in Agra, in July; on: on Monday; at: at six; to: go to work; from: from India."),
("Articles","a सामान्यतः consonant sound से पहले; an vowel sound से पहले; the किसी विशेष या ज्ञात वस्तु के लिए। उदाहरण: a book, an apple, the sun."),
("राय देने के वाक्य","In my opinion…; I agree because…; I see your point, but…; I am not sure; Could you give an example?"),
("इंटरव्यू अभ्यास","Tell me about yourself. / What are your strengths? / Why do you want this job? / What experience do you have? / When can you join?"),
("Listening रणनीति","पहली बार मुख्य विषय समझें; दूसरी बार नाम, स्थान और संख्या पहचानें; प्रश्न पूरा सुनें; कहें: Could you repeat that, please?"),
("अंतिम आत्म-मूल्यांकन","क्या मैं 1 मिनट परिचय दे सकता हूँ? क्या मैं प्रश्न पूछ सकता हूँ? क्या मैं Past और Future बता सकता हूँ? क्या मैं 2 मिनट बोल सकता हूँ?")
]
for title,body in reference:
    story += [P(title,"CourseHead"),P(body),P("अभ्यास और अपने नोट्स","CourseSub")]
    for _ in range(9): story.append(P("____________________________________________________________________________"))
    story.append(PageBreak())

def footer(canvas,doc):
    canvas.saveState()
    canvas.setStrokeColor(colors.HexColor("#B7C6D6"))
    canvas.line(18*mm,15*mm,A4[0]-18*mm,15*mm)
    canvas.setFont("Helvetica",8)
    canvas.setFillColor(colors.HexColor("#555555"))
    canvas.drawString(18*mm,10*mm,"Mera English AI | Speaking Course")
    canvas.drawRightString(A4[0]-18*mm,10*mm,f"Page {doc.page}")
    canvas.restoreState()

SimpleDocTemplate(str(OUT),pagesize=A4,rightMargin=18*mm,leftMargin=18*mm,topMargin=17*mm,bottomMargin=21*mm,
                  title="Mera English AI Professional Speaking Course").build(story,onFirstPage=footer,onLaterPages=footer)
print(f"Generated {OUT} ({OUT.stat().st_size} bytes)")
