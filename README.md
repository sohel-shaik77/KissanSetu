# 🌱 Kissan Setu – Farmer Connect Platform

## About the Project

Kissan Setu is a full-stack web application developed to connect farmers directly with customers through an online agricultural marketplace. Farmers can list their products, upload images, manage available stock, and receive customer orders. Customers can browse products, compare prices, add items to their cart, and place orders.

The main objective of this project is to reduce dependence on middlemen, improve market accessibility for farmers, and make agricultural product purchasing easier and more transparent.

## Features

### Customer Module
- Customer registration and login
- Browse available agricultural products
- Search, filter, and sort products
- View product details and farmer-uploaded images
- Select product quantities
- Add and remove products from the shopping cart
- Place orders
- Manage account details and favourites
- Logout functionality

### Seller Module
- Seller registration and login
- Add agricultural products with images
- Edit and manage product listings
- Update product availability and stock
- View customer orders
- Accept or reject customer orders

## Technologies Used

| Technology | Purpose |
|---|---|
| React.js | Frontend development |
| JavaScript | Application functionality |
| HTML5 | Web page structure |
| CSS3 | User interface styling |
| Java | Backend development |
| Spring Boot | REST API development |
| MySQL | Database management |
| Maven | Backend build management |
| Git and GitHub | Version control |

## Project Structure

```text
KissanSetu/
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── styles/
│   │   └── App.jsx
│   └── package.json
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── pom.xml
│   └── local.properties
│
└── README.md
```

## Installation and Setup

### Prerequisites

- Java 25
- Node.js and npm
- MySQL
- MySQL Workbench (recommended)
- Git

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd KissanSetu
```

### 2. Configure MySQL

Create or restore the required database named `kissanSetu`.

Configure the database connection using your MySQL credentials.

### 3. Configure Backend

Create a file named `local.properties` inside the `backend` folder.

Add your database credentials:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_DATABASE_PASSWORD
```

Replace the password with your actual MySQL password.

**Important:** Do not upload `local.properties` or any file containing database credentials to GitHub.

### 4. Run the Backend

Open a terminal inside the backend folder and execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL:

http://localhost:8080

### 5. Run the Frontend

Open another terminal inside the frontend folder and execute:

```bash
npm install
npm run dev
```

Frontend URL:

http://localhost:5173



## Future Improvements

- Enhanced authentication and authorization
- Improved mobile responsiveness
- Advanced product quantity and unit conversion
- Customer order history
- Additional testing and performance improvements

## Project Status

The project is under development. Existing features are being tested, and additional improvements are planned.

## Author

**Sohel Shaik**

Full Stack Web Development Project