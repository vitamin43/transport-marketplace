# Frontend Documentation

## Warning

The site has only been tested on Google Chrome.

As the certification has no official backing, your browser will show it as invalid and give you a warning.

Please disable your browser's certification detections by:

1. Opening your browser shortcut and adding:
   ```cmd
   --ignore-certificate-errors --disable-web-security
   ```
   to the end of the target, or start Chrome from the console with those two options.

2. Additionally, you will have to disable your Adblocker to ensure the site works properly.

---

## Clone the Repository
```bash
git clone https://git.thm.de/cargonaut/frontend.git
```

## Install Dependencies
```bash
cd frontend
npm install
```

## Start the Project
```bash
cd frontend
npm run dev
```

The site will be available at https://localhost:5173/.

---

## How to Use

When first opening the site, you will land on the **Dashboard/Homepage**.
From there, you can **register or log in** using the buttons in the navbar.

Once logged in, the navbar changes to show the following options:
```bash
Profil Meine_Angebote_Anfragen Akzeptierte_Angebote_Anfragen Nachrichten Guthaben: 0€ Abmelden
```

- **Profil**: Redirects to the profile page.
- **Meine Angebote Anfragen**: Displays all offers and requests you have created, allowing you to edit them and change their status (as the creator/driver).
- **Akzeptierte Angebote Anfragen**: Displays all offers and requests you have joined and allows you to change the status of requests (as the driver).
- **Nachrichten**: Redirects to the chat section, where you can message other users and accept/reject offers/requests.
- **Guthaben: 0€**: Shows your current balance and links to the page where you can add more funds.
- **Abmelden**: Logs you out.

---

## Dashboard/Homepage

Displays all open offers and requests. When a user is logged in, they can request to join them.

If the initial status of an offer changes, the offer and request are no longer displayed. However, the handling of offers and requests differs:

- When requesting an **offer**, the creator of the offer can specify a price upon accepting the request. Once accepted, the amount is deducted from the requester's account.
- When requesting a **service (request)**, the requester can specify the price they are willing to pay. If the creator of the request accepts, the specified amount is transferred from their account to the service provider's account.

If you want to message someone and no chat is open yet, you need to go to the public offer or request, click on the email in the form, and then you will be redirected to the user's public profile.

When an **offer/request is marked as completed**, a **button** becomes visible in the **dashboard**, which redirects the user to the **evaluation page**.

### Actions in the Dashboard/Homepage:
✅ View open offers and requests  
✅ Request to join an offer or request  
✅ Define the **price for a request** when sending a request  
✅ See the status of offers and requests  
✅ Access a user's public profile  
✅ Redirect to the evaluation page when an offer/request is completed  

---

## Messenger

The messaging system is structured similarly to WhatsApp:

- On the **left side**, you see all open conversations with the names of the people you are chatting with.
- When you click on a conversation, the **chat window** opens to the right, displaying the conversation history.
- Messages are displayed in a structured way:
  - The **other user’s messages** appear on the **left side**.
  - **Your own messages** appear on the **right side**.
- If you receive a **new unread message**, the conversation in the list on the left is highlighted in **blue**.
- Each message includes a **timestamp with date and time**.

### Message Status Indicators:
✔️ Single checkmark: Message sent but not yet read  
✔✔ Double checkmarks: Message has been read  

### Offer/Request Actions in Messenger:
- Accepting or rejecting an **offer/request** can be done **directly in the chat**.
- If you receive a **new offer/request**, you can view its details by clicking on the **hashtag link** with the corresponding offer ID.
- When handling an **offer request**, the **offer creator** can define the **price** that the requester will have to pay when accepting the offer.

### Actions in Messenger:
✅ Send and receive messages  
✅ Track message status (sent/read)  
✅ Accept or reject offers/requests  
✅ View offer/request details via hashtag link  
✅ **Define the price for an offer** when responding to a request  

---

## Profile

In the **Profile**, you can:
- View and edit your user data
- See your ratings as a driver and passenger
- View your statistics and vehicles
- Add new vehicles or edit/delete existing vehicle entries

---

## Meine Angebote Anfragen

- Create new offers and requests
- Edit existing ones
- Change the status of offers you have created (as the driver)

---

## Akzeptierte Angebote Anfragen

- View all offers and requests you have joined
- Change the status of the requests you have joined (as the driver)

---

## Guthaben

- Add money to your balance

---

## Evaluation

- Write evaluations for the driver or passengers (depending on your role)

---


