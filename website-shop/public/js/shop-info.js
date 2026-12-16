var CURRENT_PAGE = 'SHOPINFO';


var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId");

console.log(isLoggedIn, endUserDocumentId);

var userShopDocumentId = '';
var categoryInfo = ['All'];

console.log(userShopAuthId);

var QUERY_SHOP_INFO = firebase.firestore().collection('Shops');
var QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce');

$(document).ready(function () {
    QUERY_SHOP_INFO.doc(userShopAuthId).get().then((doc) => {
        userShopDocumentId = doc.id;
        document.title = doc.data().shopName;
        document.querySelector('.shop_name').innerHTML = doc.data().shopName;
        document.getElementById('renderShopLogo').src = doc.data().shopLogo;
    }).then(() => {
        console.log(userShopDocumentId);
        QUERY_SHOP_INFO = QUERY_SHOP_INFO.doc(userShopDocumentId);
        renderContactUs(QUERY_SHOP_INFO);
    }).then(() => {
        QUERY_SHOP_PRODUCTS.where('shopID', '==', userShopAuthId).limit(4).get().then((shopCategoey) => {
            $("#renderOtherProductsInfo").empty();
            if (shopCategoey.size === 0) {
                console.log("No Products Found!");
                document.getElementById('hideOtherProductsheader').classList.add('d-none');
                document.getElementById('renderOtherProductsInfo').classList.add('d-none');
                return;
            } else {
                document.getElementById('hideOtherProductsheader').classList.remove('d-none');
                document.getElementById('renderOtherProductsInfo').classList.remove('d-none');
            }
            shopCategoey.forEach((doc) => {
                renderProductsInfo(doc.id, doc.data());
            })
        })
    })
});

function showButtons(card, docId) {
    document.getElementById(`${docId}-image-0`).classList.add('d-none');
    document.getElementById(`${docId}-image-1`).classList.remove('d-none');
}

function hideButtons(card, docId) {
    document.getElementById(`${docId}-image-0`).classList.remove('d-none');
    document.getElementById(`${docId}-image-1`).classList.add('d-none');
}


function renderProductsInfo(docId, data) {
    var thisIdAddedToCart = false;
    if (productCollection.length > 0) {
        const indexOfProduct = productCollection.findIndex(item => Object.keys(item)[0] === docId);
        if (indexOfProduct !== -1) {
            // console.log("Index of", docId, ":", indexOfProduct);
            thisIdAddedToCart = true;
        }
    }
    const ImageCOll = !data.images ? [data.image] : data.images;

    $("#renderOtherProductsInfo").append(`
        <div class="col-6 col-xl-3 col-lg-3 col-md-3 col-sm-6">
            <div id="${docId}-productinfo" class="card card-product rounded-0 position-relative" style="cursor: pointer;">
                <div style="position: absolute; top: -4px; right: 0;">
                    <span class="badge bg-success rounded-0 ${data.discount === 0 ? 'd-none' : ''} shadow-none border-0" disabled>
                        ${data.discount}% Off
                    </span>
                </div>
                <div onclick="clicktogetfullinfoOfproduct('${docId}')" class="product-image-res" onmouseover="showButtons( this, '${docId}' )" onmouseout="hideButtons( this, '${docId}' )">
                    <img id="${docId}-image-0" style="width: 100%; height: 250px; object-fit: contain;" class="${docId}-image-0 card-img-top"
                        src="${ImageCOll[0]}" alt="">
                    <img id="${docId}-image-1" style="width: 100%; height: 250px; object-fit: contain;" class="${docId}-image-1 d-none card-img-top"
                        src="${ImageCOll[1] ? ImageCOll[1] : ImageCOll[0]}"
                        alt="">
                </div>
                <div class="card-body text-center">
                    <h6 class="product-name-trucut" onclick="clicktogetfullinfoOfproduct('${docId}')" >${data.title}</h6>
                    <h6 onclick="clicktogetfullinfoOfproduct('${docId}')" ><span class="${data.discount === 0 ? 'd-none' : ''}" style="font-size: 12px; text-decoration: line-through;">₹ ${data.price ? data.price : 0}</span>
                        <span style="font-size: 13px; font-weight: 700;"><span class="${data.discount === 0 ? 'd-none' : ''}"> From</span> ₹ ${data.nextPrice ? data.nextPrice : 0}</span>
                    </h6>
                    <div class="mt-3" id="updateCartOption-${docId}">
                        <button type="button" ${thisIdAddedToCart === false ? `id="addtocart-${docId}" onclick="clickToAddCartFromEnd('${docId}')"` : `id="removefromcart-${docId}" onclick="clickToRemoveCartFromEnd('${docId}')"`} class="btn btn-warning border-0 shadow-sm rounded-0">
                            ${thisIdAddedToCart ? 'ADDED' : 'ADD TO CART'}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `);
}


function renderContactUs(query) {
    query.get().then((doc) => {
        if (doc.exists) {
            renderFunctionUrl(doc.data().facebook || '', doc.data().instagram || '', doc.data().youtube || '');
            renderShopData(doc.id, doc.data());
            $("#footer-contact-info").html(`
                <div>${doc.data().address || doc.data().location}</div>
                <div>${doc.data().contactNumber}</div>
                <div>${doc.data().email}</div>
            `);
        } else {
            console.log("NTG");
        }
    })
}


function renderShopData(docId, data) {
    $("#renderShopInformation").html(`
        <div class="col-12 col-xl-3 col-lg-3 col-md-3 col-sm-12 text-center">
            <div class="card border-0 card-product-view shadow-none rounded-0" id="${docId}-logo">
                <img id="shop-logo-preview" class="card-img-top rounded-0" src="${data.shopLogo}"
                    alt="">
            </div>
        </div>
        <div class="col-12 col-xl-9 col-lg-9 col-md-9 col-sm-12">
            <div class="card card-shop rounded-0 shadow-none border-0" id="${docId}-details">
                <div class="card-body">
                    <table class="table table-borderless">
                        <tr>
                            <th>Shop Name</th>
                            <th>:</th>
                            <td>${data.shopName}</td>
                        </tr>
                        <tr>
                            <th>Shop Owner Name</th>
                            <th>:</th>
                            <td>${data.founderName || data.Foundername}</td>
                        </tr>
                        <tr>
                            <th>Contact Number</th>
                            <th>:</th>
                            <td>${data.contactNumber}</td>
                        </tr>
                        <tr>
                            <th>Shop Description</th>
                            <th>:</th>
                            <td>${data.description}</td>
                        </tr>
                    </table>
                </div>
            </div>
        </div>
    `);
}



function clicktogetfullinfoOfproduct(docid) {
    console.log(docid);
    window.location.href = `./product-info.html?shop_id=${userShopAuthId}/product_id=${docid}`;
}