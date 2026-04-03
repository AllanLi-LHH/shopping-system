// MongoDB Initialization Script for Item Service
// Database: item_detail_db
// Collection: item_details

// Connect to MongoDB
// mongosh "mongodb://root:MyStrongPassword123!@38.55.129.239:27017/admin"

// Switch to database
db = db.getSiblingDB('item_detail_db');

// Drop existing collection (optional, use with caution)
// db.item_details.drop()

// Create collection with validation
db.createCollection("item_details", {
    validator: {
        $jsonSchema: {
            bsonType: "object",
            required: ["_id", "description"],
            properties: {
                _id: {
                    bsonType: "long",
                    description: "Item ID - must match MySQL items.id (BIGINT)"
                },
                description: {
                    bsonType: "string",
                    description: "Detailed item description"
                },
                imageUrls: {
                    bsonType: ["array"],
                    items: {
                        bsonType: "string"
                    },
                    description: "Array of image URLs"
                },
                metadata: {
                    bsonType: "object",
                    description: "Additional item metadata (brand, specs, etc.)"
                },
                createdAt: {
                    bsonType: "date",
                    description: "Creation timestamp"
                },
                updatedAt: {
                    bsonType: "date",
                    description: "Last update timestamp"
                }
            }
        }
    }
})

// Create indexes
db.item_details.createIndex({ "createdAt": 1 })
db.item_details.createIndex({ "metadata.brand": 1 })
db.item_details.createIndex({ "metadata.category": 1 })

// Insert sample item details (ID must match MySQL items table)
db.item_details.insertMany([
    {
        _id: NumberLong(1),
        description: "The iPhone 15 Pro features the powerful A17 Pro chip, a customizable Action button, the most powerful iPhone camera system ever, and USB-C connectivity. Crafted in aerospace-grade titanium with a textured matte glass back. Available in Natural Titanium, Blue Titanium, White Titanium, and Black Titanium.",
        imageUrls: [
            "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=800",
            "https://images.unsplash.com/photo-1695048133579-7b3ae9a97d80?w=800",
            "https://images.unsplash.com/photo-1695048133353-fb154d48fbf6?w=800"
        ],
        metadata: {
            brand: "Apple",
            model: "iPhone 15 Pro",
            color: "Natural Titanium",
            storage: "256GB",
            screen: "6.1-inch Super Retina XDR",
            camera: "48MP Main | 12MP Ultra Wide | 12MP Telephoto",
            battery: "Up to 23 hours video playback",
            chip: "A17 Pro chip",
            features: ["Dynamic Island", "Always-On display", "ProMotion", "Action button", "USB-C"]
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(2),
        description: "MacBook Pro with M3 Pro chip delivers exceptional performance for demanding workflows. Features a stunning Liquid Retina XDR display, up to 18 hours of battery life, and an advanced camera and audio system. Perfect for creative professionals.",
        imageUrls: [
            "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800",
            "https://images.unsplash.com/photo-1611186871348-b1ce696e52c9?w=800",
            "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=800"
        ],
        metadata: {
            brand: "Apple",
            model: "MacBook Pro 16-inch",
            color: "Space Black",
            processor: "Apple M3 Pro chip",
            memory: "18GB Unified Memory",
            storage: "512GB SSD",
            display: "16.2-inch Liquid Retina XDR",
            battery: "Up to 18 hours",
            ports: ["3x Thunderbolt 4", "HDMI", "SDXC card slot", "MagSafe 3"],
            features: ["Magic Keyboard with Touch ID", "Force Touch trackpad", "Studio-quality mics"]
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(3),
        description: "AirPods Pro (2nd generation) feature up to 2x more Active Noise Cancellation, Adaptive Transparency, and Personalized Spatial Audio. The H2 chip delivers smarter noise cancellation and superior sound. Includes MagSafe Charging Case with precision finding and speaker.",
        imageUrls: [
            "https://images.unsplash.com/photo-1606841837239-c5a1a4a07af7?w=800",
            "https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?w=800",
            "https://images.unsplash.com/photo-1572569511254-d8f925fe2cbb?w=800"
        ],
        metadata: {
            brand: "Apple",
            model: "AirPods Pro (2nd generation)",
            color: "White",
            chip: "Apple H2",
            features: [
                "Active Noise Cancellation",
                "Adaptive Transparency",
                "Personalized Spatial Audio",
                "Touch control",
                "IPX4 water resistance"
            ],
            battery: "Up to 6 hours listening time (ANC on)",
            case: "MagSafe Charging Case with speaker and lanyard loop",
            connectivity: "Bluetooth 5.3"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(4),
        description: "iPad Air features the powerful M1 chip in a gorgeous 10.9-inch Liquid Retina display. With Touch ID, advanced cameras, blazing-fast 5G and Wi-Fi 6, USB-C, and support for Magic Keyboard and Apple Pencil.",
        imageUrls: [
            "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=800",
            "https://images.unsplash.com/photo-1585790050230-5dd28404f456?w=800",
            "https://images.unsplash.com/photo-1561154464-82e9adf32764?w=800"
        ],
        metadata: {
            brand: "Apple",
            model: "iPad Air (5th generation)",
            color: "Space Gray",
            chip: "Apple M1",
            display: "10.9-inch Liquid Retina",
            storage: "64GB",
            camera: "12MP Wide | 12MP Ultra Wide front",
            connectivity: "5G | Wi-Fi 6",
            features: ["Touch ID", "Apple Pencil (2nd gen) support", "Magic Keyboard support"],
            battery: "Up to 10 hours"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(5),
        description: "Apple Watch Series 9 features a stunning Always-On Retina display, advanced health sensors, and the most powerful Apple Watch chip ever. Track your workouts, monitor your health, and stay connected.",
        imageUrls: [
            "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=800",
            "https://images.unsplash.com/photo-1510017868568-3ddf77d2a408?w=800",
            "https://images.unsplash.com/photo-1434494878577-86c23bcb06b9?w=800"
        ],
        metadata: {
            brand: "Apple",
            model: "Apple Watch Series 9",
            color: "Midnight Aluminum",
            size: "45mm",
            chip: "S9 SiP",
            display: "Always-On Retina LTPO OLED",
            sensors: ["Blood Oxygen", "ECG", "Heart rate", "Temperature"],
            features: [
                "Double Tap gesture",
                "Precision Finding for iPhone",
                "Crash Detection",
                "Fall Detection",
                "Water resistant 50m"
            ],
            battery: "Up to 18 hours",
            connectivity: "GPS + Cellular"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(6),
        description: "Nike Air Max combines iconic style with innovative comfort. Featuring visible Air cushioning, durable construction, and breathable mesh upper. Perfect for running and everyday wear.",
        imageUrls: [
            "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800",
            "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=800",
            "https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=800"
        ],
        metadata: {
            brand: "Nike",
            model: "Air Max",
            color: "Black/White",
            sizes: ["US 7", "US 8", "US 9", "US 10", "US 11", "US 12"],
            material: "Mesh upper with synthetic overlays",
            sole: "Rubber outsole with visible Air cushioning",
            features: ["Air Max cushioning", "Breathable mesh", "Padded collar", "Durable rubber outsole"],
            category: "Running Shoes"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(7),
        description: "Adidas Ultraboost delivers incredible energy return with responsive Boost cushioning. Engineered with Primeknit upper for adaptive support and a Continental rubber outsole for superior grip.",
        imageUrls: [
            "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=800",
            "https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=800",
            "https://images.unsplash.com/photo-1560769629-975ec94e6a86?w=800"
        ],
        metadata: {
            brand: "Adidas",
            model: "Ultraboost",
            color: "Core Black",
            sizes: ["US 7", "US 8", "US 9", "US 10", "US 11", "US 12"],
            material: "Primeknit textile upper",
            sole: "Continental rubber outsole",
            cushioning: "Boost midsole",
            features: ["Energy return", "Adaptive fit", "Premium comfort", "All-day wear"],
            category: "Running Shoes"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(8),
        description: "Samsung Galaxy S24 features the latest Snapdragon processor, stunning AMOLED display, advanced camera system, and all-day battery life. Experience mobile AI and photography at its best.",
        imageUrls: [
            "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=800",
            "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800",
            "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=800"
        ],
        metadata: {
            brand: "Samsung",
            model: "Galaxy S24",
            color: "Phantom Black",
            storage: "256GB",
            display: "6.2-inch Dynamic AMOLED 2X",
            processor: "Snapdragon 8 Gen 3",
            camera: "50MP Main | 12MP Ultra Wide | 10MP Telephoto",
            battery: "4000mAh with 25W fast charging",
            features: ["AI photo editing", "Circle to Search", "120Hz refresh rate", "5G"],
            os: "Android 14 with One UI 6"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(9),
        description: "Sony WH-1000XM5 headphones deliver industry-leading noise cancellation, exceptional sound quality, and all-day comfort. Features 8 microphones for crystal-clear calls and 30-hour battery life.",
        imageUrls: [
            "https://images.unsplash.com/photo-1545127398-14699f92334b?w=800",
            "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=800",
            "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800"
        ],
        metadata: {
            brand: "Sony",
            model: "WH-1000XM5",
            color: "Black",
            type: "Over-ear wireless headphones",
            drivers: "30mm",
            features: [
                "Industry-leading noise cancellation",
                "Adaptive Sound Control",
                "Speak-to-Chat",
                "Multipoint connection",
                "LDAC Hi-Res audio"
            ],
            battery: "Up to 30 hours (ANC on)",
            charging: "USB-C quick charging",
            connectivity: "Bluetooth 5.2"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        _id: NumberLong(10),
        description: "Kindle Paperwhite features a 6.8-inch glare-free display, adjustable warm light, and weeks of battery life. Read comfortably indoors and outdoors with waterproof design (IPX8).",
        imageUrls: [
            "https://images.unsplash.com/photo-1592503254549-d83d24a4dfab?w=800",
            "https://images.unsplash.com/photo-1585255318859-f5c15f4cffe9?w=800",
            "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=800"
        ],
        metadata: {
            brand: "Amazon",
            model: "Kindle Paperwhite (11th generation)",
            color: "Black",
            display: "6.8-inch glare-free",
            storage: "16GB",
            features: [
                "Adjustable warm light",
                "Waterproof (IPX8)",
                "Weeks of battery life",
                "USB-C charging",
                "Bluetooth audiobook support"
            ],
            resolution: "300 ppi",
            weight: "205g",
            connectivity: "Wi-Fi"
        },
        createdAt: new Date(),
        updatedAt: new Date()
    }
])

// Verify insertion
print("\n=== Inserted Item Details ===")
db.item_details.find().forEach(item => {
    print(`ID: ${item._id} - ${item.metadata.brand} ${item.metadata.model}`)
})

print("\n=== Collection Stats ===")
print(`Total documents: ${db.item_details.countDocuments()}`)

print("\n=== Indexes ===")
db.item_details.getIndexes().forEach(index => {
    print(`${index.name}: ${JSON.stringify(index.key)}`)
})

print("\n✅ MongoDB initialization complete!")
print("\nNote: These IDs must match the MySQL items table.")
print("MySQL: item_db.items (id 1-10)")
print("MongoDB: item_detail_db.item_details (_id 1-10)")
