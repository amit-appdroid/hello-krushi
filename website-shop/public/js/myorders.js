var CURRENT_PAGE = 'MY ORDERS';
var lastVisible = null;
var isLoggedIn = localStorage.getItem("isLoggedIn") || 'true';
var endUserDocumentId = localStorage.getItem("endUserDocumentId") || 'z3r9tJTp1cMspKvo3zdRQqrhkF23';
var userShopDocumentId = '';
var productCollection = [];

console.log("Logged in:", isLoggedIn, "End User ID:", endUserDocumentId);

const QUERY_SHOP_INFO = firebase.firestore().collection('Shops');
const QUERY_SHOP_LEADUSERS = firebase.firestore().collection('LeadUsers').where('shopId', '==', userShopAuthId);

$(document).ready(async function () {
    try {
        // Fetch Shop Info
        const shopDoc = await QUERY_SHOP_INFO.doc(userShopAuthId).get();
        if (shopDoc.exists) {
            const shopData = shopDoc.data();
            userShopDocumentId = shopDoc.id;
            $(".shop_name").text(shopData.shopName || 'No Shop Name');
            $("#renderShopLogo").attr("src", shopData.shopLogo || 'default-logo.png');
        } else {
            console.warn("Shop document not found.");
        }

        // Load initial page
        await NextPage();
    } catch (error) {
        console.error("Error loading shop or products:", error);
    }
});

function renderProductsInfo(docId, data) {
    console.log(data)
    const productImage = data.productImage || 'default-product.jpg';
    const productName = data.productName || 'Unnamed Product';
    const userName = data.userName || 'N/A';
    const userContact = data.userContact || 'N/A';
    const userAddress = data.userAddress || 'N/A';

    $("#renderleadusersdata").append(`
        <div class="col-6 col-xl-3 col-lg-3 col-md-4 col-sm-6 card-products">
            <div id="${docId}-productinfo" class="card card-product shadow-sm rounded-0 position-relative" style="cursor: pointer;"> 
                <div class="product-image-res">
                    <img id="${docId}-image-0" style="width: 100%; height: 250px; object-fit: contain;" class="${docId}-image-0 card-img-top" src="${productImage}" alt="Product Image"> 
                </div>
                <div class="card-body"> 
                    <h6 class="product-name-trucut">${productName}</h6>  
                    <h6 class="product-name-trucut">User Name: ${userName}</h6>  
                    <h6 class="product-name-trucut">Contact: ${userContact}</h6>  
                    <h6 class="product-name-trucut">Address: ${userAddress}</h6>  
                </div>
            </div>
        </div>
    `);
}

async function NextPage() {
    try {
        if (!endUserDocumentId) {
            document.getElementById('loadingMoreOption').classList.remove('d-none');
            return;
        }

        let query = QUERY_SHOP_LEADUSERS.where('userId', '==', endUserDocumentId).limit(4);
        if (lastVisible) {
            query = query.startAfter(lastVisible);
        }

        const querySnapshot = await query.get();
        console.log(querySnapshot.size)

        if (querySnapshot.size === 0) {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            return;
        }

        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        document.getElementById('loadingMoreOption').classList.remove('d-none');

        querySnapshot.forEach(doc => {
            console.log(doc.id)
            renderProductsInfo(doc.id, doc.data());
        });

        // Auto-load next page after 2 seconds (optional)
        setTimeout(() => {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            NextPage();
        }, 2000);
    } catch (error) {
        console.error("Error loading next page:", error);
        document.getElementById('loadingMoreOption').classList.add('d-none');
    }
}
