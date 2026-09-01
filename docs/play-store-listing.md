# Play Store Listing Metni (Taslak — Faz 6)

> Kopyala-yapıştır için hazır. Play Console'da **Store presence → Main store listing** altındaki
> ilgili alanlara doğrudan yapıştırılabilir. Dil: **İngilizce** — research-report.md'deki ASO
> bulguları (aşağıda kaynak gösterilen terimler) Google Play'in İngilizce/global aramalarına dayanıyor;
> bu yüzden listing İngilizce yazıldı (uygulamanın kendisi ve iç dokümantasyon Türkçe kalmaya devam
> ediyor — bu bir pazarlama dili kararı, geliştirme dili değil). Türkçe pazar için ayrı bir yerelleştirme
> Faz 6 kapsamı dışında, ileride değerlendirilebilir.

---

## Title (max 30 karakter)

```
FocusAssist: ADHD Focus Timer
```

29/30 karakter. "ADHD" + "Focus Timer" ikisi de research-report.md'de düşük zorluk/yüksek hacim
penceresinde ("focus timer": Arama 18, Hacim 4610, KD 14 — yeşil bölge; "adhd task manager": Trafik 69,
Zorluk 43 — yüksek talep/orta rekabet). "Task manager" başlığa sığmadığı için kısa açıklamaya taşındı.

## Short Description (max 80 karakter)

```
ADHD-friendly focus timer & task breakdown. Gentle nudges, no guilt, no shame.
```

78/80 karakter. "Task breakdown" ve "focus timer" ana ASO terimlerini taşıyor; "gentle"/"no guilt/shame"
research-report.md'deki nörodivergent pazarlama kuralına (agresif/FOMO taktikleri yerine sakin dil)
doğrudan referans.

## Full Description (max 4000 karakter)

```
Starting a task is the hardest part — FocusAssist was designed with ADHD in mind to help you get unstuck and actually begin.

Most productivity apps are good at reminding you what to do. Almost none of them help when you open the app, see the task, and still can't start. FocusAssist focuses on that exact moment.

WHAT MAKES FOCUSASSIST DIFFERENT

✦ AI Task Breakdown
Type in anything — "clean the kitchen," "reply to that email," "do the taxes" — and FocusAssist breaks it into small, concrete first steps. No more staring at a huge task wondering where to begin.

✦ Gentle, Near-Real-Time Focus Nudges
When you open a distracting app during a focus session, FocusAssist notices within seconds and sends a kind, judgment-free reminder — never a scolding pop-up. You choose which apps count as distracting, how often you're nudged, and the tone of the message (gentle, direct, or playful).

✦ A Focus Timer That Doesn't Punish You
A simple, reliable circular timer for focus and break sessions — fully adjustable, not locked into a fixed 25/5 split. If you stop a session early, you get a neutral summary of what you accomplished, never a guilt trip. Left a task sitting for a few days? It just waits for you — no red flags, no broken streaks.

BUILT FOR HOW YOUR BRAIN ACTUALLY WORKS

- No accounts, no sign-up. Your tasks and focus history stay on your device.
- No shame-based design. No punishing colors, no broken streaks, no aggressive notifications.
- You control the pace: adjust focus/break lengths, nudge frequency, and tone anytime in Settings.

FREE FEATURES
Task list, focus timer, distraction detection and gentle nudges, and offline task breakdown are always free — no account, no paywall.

PREMIUM (OPTIONAL)
Cloud-powered AI task breakdown for more detailed, personalized steps. Try it free for 7 days; cancel anytime, no pressure.

IMPORTANT
FocusAssist is a productivity tool, not a medical device. It is not intended to diagnose, treat, or cure ADHD or any other condition. If you have concerns about ADHD or focus difficulties, please talk to a qualified healthcare professional.

Built by a solo developer who cares about getting this right for the ADHD community. Feedback is always welcome.
```

2236/4000 karakter — bilinçli olarak boşluk bırakıldı, gerçek ekran görüntüleri/kullanıcı geri
bildirimleri eklenecekse (Faz 6 kapalı test sonrası) genişletilebilir.

---

## Kategori ve Uyum Notları

- **Kategori**: Productivity (Health & Fitness veya Medical DEĞİL — bkz. CLAUDE.md Kritik Kısıtlar).
- Açıklamanın hiçbir yerinde "treats", "cures", "therapy" gibi tıbbi iddia kelimeleri YOK — sadece
  "designed with ADHD in mind" / "helps you get unstuck" gibi research-report.md'de güvenli kabul
  edilen dil kalıpları kullanıldı (Llama Life ve Goblin Tools'un kullandığı, kanıtlanmış-güvenli dil).
- "IMPORTANT" bloğu açık bir tıbbi sorumluluk reddi içeriyor — Apple/Google'ın sağlık iddiası
  incelemesine (bkz. research-report.md § Regülasyon) karşı ek bir güvenlik katmanı.

## ASO Kaynak Terimleri (research-report.md'den, referans — Play Console'a doğrudan girilen bir alan değil)

| Terim | Hacim/Trafik | Zorluk | Kullanıldığı Yer |
|---|---|---|---|
| adhd task manager | Trafik 69 | Zorluk 43 (orta) | Title, kategori konumlandırması |
| focus timer | Hacim 4610, Arama 18 | KD 14 (düşük) | Title, short description |
| adhd (nitelikli uzun kuyruk) | — | düşük | Title, short description, açıklama boyunca |
| task breakdown / task initiation | — | — | Açıklamanın ana hook'u (pazar boşluğu, research-report.md § 2) |

## Ekran Görüntüleri ve Grafikler (Faz 6 kapsamı DIŞINDA — bu oturumda üretilmedi)

Play Console en az 2 telefon ekran görüntüsü istiyor (önerilen: 4-8). Bunlar gerçek cihazda/emulator'de
çekilmeli (bu oturumda bağlı bir cihaz yoktu) — bkz. `docs/launch-checklist.md`.
