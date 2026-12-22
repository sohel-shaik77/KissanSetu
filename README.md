# 🌱 Kissan Setu – Farmer Connect Platform

## About the Project

Kissan Setu is a full-stack web application that connects farmers directly with customers through an online agricultural marketplace.

Farmers can register, upload their agricultural products, manage product listings, and receive customer orders. Customers can browse available products, compare prices, add products to their cart, and place orders.

The main goal is to reduce dependency on middlemen, improve transparency in agricultural trading, and help farmers reach customers directly.

## Features

### 👨‍🌾 Farmer / Seller Module
- Seller registration and login.
- Add agricultural products with images.
- Update and manage product details.
- Manage product availability and stock.
- View customer orders.
- Accept or reject orders.

### 🛒 Customer Module
- Customer registration and login.
- Browse available agricultural products.
- Search, filter, and sort products.
- View product details and images uploaded by sellers.
- Add products to favourites.
- Add products to the shopping cart.
- Select product quantities.
- Place orders.
- Access account details and logout.

## Technologies Used

| Part | Technology |
|---|---|
| Frontend | React.js, JavaScript |
| UI | HTML5, CSS3 |
| Backend | Java, Spring Boot |
| Database | MySQL |
| Build Tool | Maven |
| Version Control | Git and GitHub |

## Project Structure

```text
KissanSetu/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── uploads/
│   ├── pom.xml
│   └── mvnw.cmd
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── pages/
│   │   └── styles/
│   ├── package.json
│   └── vite.config.js
│
├── .gitignore
└── README.md
```

## Prerequisites

Make sure you have installed:

- Java JDK (compatible with the project)
- Node.js and npm
- MySQL Server
- MySQL Workbench (optional, for database management)
- Git

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/sohel-shaik77/KissanSetu.git
cd KissanSetu
```

### 2. Database Configuration

1. Start MySQL Server.
2. Create a database named `kissanSetu`.
3. Configure your database credentials locally.

Create a `local.properties` file inside the `backend` folder:

```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Replace the placeholders with your local MySQL credentials.

**Important:** Do not upload `local.properties` or database passwords to GitHub.

### 3. Run the Backend

Open a terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend URL:

`http://localhost:8080`

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

`http://localhost:5173`

## Future Improvements

- Enhanced authentication and security.
- Improved mobile responsiveness.
- Additional order management features.
- Better search and product discovery.
- More testing and performance improvements.

## Project Status

**Under Development** – Core customer and seller workflows have been implemented, with further testing and improvements ongoing.

## Author

**Sohel**

Full Stack Web Development Project

GitHub: https://github.com/sohel-shaik77
