const functions = require("firebase-functions");
const admin = require("firebase-admin");
const express = require('express');
const cors = require('cors');
const serviceAccount = require("./serviceKey.json");
const serviceAccount2 = require("./hellokrushi-service.json");
const serviceAccount3 = require("./serviceKeyJain.json");

// Initialize the first Firestore database
const app1 = admin.initializeApp({
    credential: admin.credential.cert(serviceAccount),
}, 'app1');

// Initialize the second Firestore database
const app2 = admin.initializeApp({
    credential: admin.credential.cert(serviceAccount2),
}, "app2");


// Initialize the second Firestore database
const app3 = admin.initializeApp({
    credential: admin.credential.cert(serviceAccount3),
}, "app3");


const app = express();
app.use(cors({ origin: true }));
app.use(express.json());

// Function to check and get a value every 5 minutes
exports.scheduledFunction = functions.pubsub.schedule('every 5 minutes').onRun(async (context) => {
    try {
        const response = await fetch('https://gamewinlotteryapi.666club.in/INR/game/way/LOTFEDERAL5/period?lang=en&currency=INR&game_way=LOTFEDERAL5&needAuth=true');
        const data = await response.json();

        // Assuming data is your API response object and you are extracting the date from data.data[1].end
        const endDate = new Date(data.data[1].end);

        // Convert the date to UTC midnight
        endDate.setHours(0, 0, 0, 0);

        // Convert the date to seconds since the Unix epoch
        const seconds = Math.floor(endDate.getTime() / 1000);

        // Create a Firestore Timestamp with seconds and nanoseconds set to zero
        const firestoreTimestamp = new admin.firestore.Timestamp(seconds, 0);

        // Log the Firestore Timestamp
        console.log(firestoreTimestamp);

        // Add data to Firestore
        const winLotteryRef = admin.firestore(app1).collection('WinLottieryData').doc();
        await winLotteryRef.set({
            added: firestoreTimestamp,
            timerCheck: admin.firestore.Timestamp.now(),
            ...data.data[1]
        });

        console.log('Data successfully uploaded at ', new Date());
    } catch (error) {
        console.error('Error fetching or uploading data: ', error);
    }
    return null;
});

app.get('/counts', async (req, res) => {
    try {
        const collections = [
            'Userinfo',
            'postFeedData',
            'ECommerce',
            'Sheti',
            'reported',
        ];

        // Create promises for counting documents in each collection
        const promises = collections.map(collection => {
            if (collection === 'reported') {
                return admin.firestore(app2).collection('postFeedData').where(collection, '==', true).count().get().then(snapshot => { return snapshot.data().count });
            } else {
                return admin.firestore(app2).collection(collection).count().get().then(snapshot => { return snapshot.data().count });
            }
        });

        // Wait for all promises to resolve
        const results = await Promise.all(promises);

        // Construct the total count object
        const totalcount = {
            users: results[0],
            feedposts: results[1],
            products: results[2],
            sheti: results[3],
            reported: results[4],
        };

        // Send the response with the total counts
        res.status(200).send(totalcount);
    } catch (error) {
        console.error('Error:', error);
        res.status(500).json({ error: 'Internal Server Error' });
    }
})

app.get('/shop_id', async (req, res) => {
    try {
        const { shop_id } = req.query;
        if(!shop_id){
            res.status(400).json({ error: 'Missing shop_id parameter' });
            return;
        }


        const docRef = await admin.firestore(app2).collection('Shops').doc(shop_id);
        const doc = await docRef.get();
        if (!doc.exists) {
            return res.status(404).json({ error: 'Shop not found' });
        }
        const data = doc.data();
        res.status(200).json(data);

    } catch (error) {
        console.error('Error:', error);
        res.status(500).json({ error: 'Internal Server Error' });
    }
})

const jsonDb = admin.firestore(app3);

app.get('/hierarchy', async (req, res) => {
    try {
        // Query the Firestore collection
        const hierarchySnapshot = await jsonDb.collection('HierarchyData').get();

        if (hierarchySnapshot.empty) {
            // If no documents are found
            return res.status(404).json({ message: "No data found" });
        }

        // Get the first document (assuming there is only one document or you want the first)
        const hierarchyData = hierarchySnapshot.docs[0].data();

        // Send the data in the response
        res.json({ message: "Yeah! I got Data", data: hierarchyData.data });

    } catch (error) {
        console.error(error);
        res.status(500).json({ message: `Error: ${error.message}` });
    }
});

app.get('/users', async (req, res) => {
    try {
        // Query the Firestore collection
        const userSnapShot = await jsonDb.collection('UsersInfo').get();

        if (userSnapShot.empty) {
            // If no documents are found
            return res.status(404).json({ message: "No data found" });
        }

        // Get the first document (assuming there is only one document or you want the first)
        const data = userSnapShot.docs.map((doc) => {
            return doc.data();
        });

        // Send the data in the response
        res.json({ message: "Yeah! I got Data", data });

    } catch (error) {
        console.error(error);
        res.status(500).json({ message: `Error: ${error.message}` });
    }
});

function findItemByUid(data, uid) {
    for (let item of data) {
        console.log("Checking item:", item);

        // If the UID matches, return the item
        if (item.uid === uid) {
            console.log("Match found:", item);
            return item;
        }

        // Check for nested objects starting with "PD"
        for (let key in item) {
            if (key.startsWith("PD") && typeof item[key] === 'object' && item[key] !== null) {
                console.log(`Recursing into nested key: ${key}`);
                const nestedItem = findItemByUid([item[key]], uid);
                if (nestedItem) {
                    return nestedItem;
                }
            }
        }
    }
    return null; // UID not found
}
// Endpoint to get hierarchy data by UID
app.get('/hierarchy-uid/:uid', async (req, res) => {
    try {

        console.log(req.params.uid);

        // Fetch the hierarchy data from Firestore
        const hierarchySnapshot = await jsonDb.collection('HierarchyData').get();

        if (hierarchySnapshot.empty) {
            return res.status(404).json({ message: "No data found" });
        }

        // Assuming the first document contains the hierarchy data
        const hierarchyData = hierarchySnapshot.docs[0].data();

        // Validate that the hierarchy data is an array
        const data = hierarchyData.data;
        if (!Array.isArray(data)) {
            return res.status(400).json({ message: "Invalid data format in Firestore document" });
        }
        console.log(data)
        // Find the item by UID
        const result = findItemByUid(data, req.params.uid);

        if (!result) {
            return res.status(404).json({ message: "Item not found" });
        }

        // Respond with the found data
        res.json({ message: "Data found", data: result });
    } catch (error) {
        console.error("Error:", error);
        res.status(500).json({ message: `Error: ${error.message}` });
    }
});

app.post('/hierarchy-update', async (req, res) => {
    try {
        const hierarchyData = req.body;  // Get the hierarchy data from the request body

        // Validate if hierarchyData exists and is an object
        if (!hierarchyData || typeof hierarchyData !== 'object') {
            return res.status(400).json({ message: "Invalid data format. Please provide valid hierarchy data." });
        }

        // Define the Firestore document reference
        const docRef = jsonDb.collection('HierarchyData').doc('44pLlCV8EGMqQq6NGBSx');

        // Perform the update operation
        await docRef.update(hierarchyData);

        // If update is successful, Firestore will not return anything; it's safe to assume the update happened
        res.json({ message: "Data successfully updated", hierarchyData });


    } catch (error) {
        console.error("Error during hierarchy data update:", error);
        res.status(500).json({ message: `Internal server error: ${error.message}` });
    }
});

// Express app setup (optional)
exports.api = functions.https.onRequest(app);
