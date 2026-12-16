var CURRENT_PAGE = 'HOME';

var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId");
var lastVisible;
console.log(isLoggedIn, endUserDocumentId, userShopAuthId);

var userShopDocumentId = '';
var categoryInfo = ['All'];

var QUERY_SHOP_INFO = firebase.firestore().collection('Shops');
var QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId);

$(document).ready(function () {
    QUERY_SHOP_INFO.doc(userShopAuthId).get().then((doc) => {
        $("#renderproductinfodata").empty();
        document.getElementById('renderShopLogo').src = doc.data().shopLogo;
        userShopDocumentId = doc.id;
        document.querySelector('.shop_name').innerHTML = doc.data().shopName;
        const keywordChips = doc.data().keywordChips || []; // Ensure it's an array
        keywordChips.forEach(keyword => {
            if (!categoryInfo.includes(keyword)) {
                categoryInfo.push(keyword); // Add only if not already in the array
            }
        });
    }).then(() => {
        renderBannerData(QUERY_SHOP_INFO.doc(userShopAuthId));
        renderContactUs(QUERY_SHOP_INFO.doc(userShopAuthId));
    }).then(() => {
        $("#renderCategeoriesCollection").html('');
        categoryInfo.forEach((category, index) => {
            $("#renderCategeoriesCollection").append(`
                <span id="category-${index}" style="cursor: pointer;" onclick="clickToFilterCategory('${category}', ${index})" class=" badge ${index === 0 ? 'bg-success text-white' : 'bg-light text-dark'} filterproductbutton shadow-sm mx-1">
                    <span>${category}</span>
                </span>
            `);
        })
        renderProductCategories();
    })

});

function renderContactUs(query) {
    query.get().then((doc) => {
        if (doc.exists) {
            renderFunctionUrl(doc.data().facebook || '', doc.data().instagram || '', doc.data().youtube || '');
            $("#footer-contact-info").html(`
                <div>${doc.data().address || doc.data().location}</div>
                <div>${doc.data().contactNumber}</div>
                <div>${doc.data().email}</div>
            `)
        } else {
            console.log("NTG");
        }
    })
}

var totalSlides = 0;
let index = 0;
let interval;

function renderBannerData(query) {
    query.collection('Banners').get().then((bannerQuery) => {
        const carouselContainer = document.querySelector(".carousel-container");
        carouselContainer.innerHTML = ""; // Clear existing content

        bannerQuery.forEach((doc) => {
            const bannerImages = doc.data().bannerImages;
            totalSlides = bannerImages.length;

            const imagesHTML = bannerImages.map((img, ind) => {
                return `<img src="${img}" alt="Slide ${ind}" class="${ind === 0 ? 'active' : ''}">`;
            }).join('');

            carouselContainer.innerHTML += imagesHTML; // Append new images
        });

        setupCarousel(); // Initialize carousel behavior
    });
}

function setupCarousel() {
    const images = document.querySelectorAll(".carousel-container img");
    const prevBtn = document.querySelector(".prevbutton");
    const nextBtn = document.querySelector(".nextbutton");

    if (totalSlides > 1) {
        prevBtn.style.display = "block";
        nextBtn.style.display = "block";
    } else {
        prevBtn.style.display = "none";
        nextBtn.style.display = "none";
    }

    function updateCarousel() {
        images.forEach((img, i) => {
            img.classList.toggle("active", i === index);
        });
    }

    function nextSlide() {
        index = (index + 1) % totalSlides;
        updateCarousel();
    }

    function prevSlide() {
        index = (index - 1 + totalSlides) % totalSlides;
        updateCarousel();
    }

    if (interval) clearInterval(interval);
    interval = setInterval(nextSlide, 3000); // Auto-slide every 3 seconds

    document.querySelector(".carousel").addEventListener("mouseenter", () => clearInterval(interval));
    document.querySelector(".carousel").addEventListener("mouseleave", () => interval = setInterval(nextSlide, 3000));

    nextBtn.addEventListener("click", nextSlide);
    prevBtn.addEventListener("click", prevSlide);
}



function renderProductCategories() {

    var ShopSize = 0;

    QUERY_SHOP_PRODUCTS.limit(12).get().then((shopCategoey) => {
        ShopSize = shopCategoey.size;
        if (ShopSize === 0) {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            return;
        }
        document.getElementById('loadingMoreOption').classList.remove('d-none');
        lastVisible = shopCategoey.docs[shopCategoey.size - 1];
        $("#renderproductinfodata").empty();
        shopCategoey.forEach((doc) => {
            console.log(doc.data())
            renderProductsInfo(doc.id, doc.data(), shopCategoey.size);
        })
    }).then(() => {
        console.log(ShopSize);
        setTimeout(() => {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            NextPage();
        }, 2000);
    })
}


async function NextPage() {

    const querySnapshot = await QUERY_SHOP_PRODUCTS.startAfter(lastVisible).limit(12).get();

    if (querySnapshot.size === 0) {
        // alert("There is no data available");
        document.getElementById('loadingMoreOption').classList.add('d-none');
        return false;
    } else {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        document.getElementById('loadingMoreOption').classList.remove('d-none');
        querySnapshot.forEach((doc) => {
            renderProductsInfo(doc.id, doc.data(), querySnapshot.size);
        })
        setTimeout(() => {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            NextPage();
        }, 3000)
    }
}


function showButtons(card, docId) {
    // console.log(docId)
    document.getElementById(`${docId}-image-0`).classList.add('d-none');
    document.getElementById(`${docId}-image-1`).classList.remove('d-none');
}

function hideButtons(card, docId) {
    document.getElementById(`${docId}-image-0`).classList.remove('d-none');
    document.getElementById(`${docId}-image-1`).classList.add('d-none');
}


function clickToFilterCategory(categoryName, index) {
    console.log(categoryName.toLowerCase(), index)

    categoryInfo.forEach((category, INDEX) => {
        if (category === categoryName) {
            document.getElementById(`category-${index}`).classList.add("bg-success", 'text-white');
            document.getElementById(`category-${index}`).classList.remove("bg-light", 'text-dark');
            if (categoryName === 'All') {
                firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId).get().then((querySnapshot) => {
                    $("#renderproductinfodata").html('');
                    if (querySnapshot.size === 0) {
                        document.getElementById('loadingMoreOption').classList.add('d-none');
                        return;
                    }
                    querySnapshot.forEach((doc) => {
                        renderProductsInfo(doc.id, doc.data(), querySnapshot.size);
                    })
                })
            } else {
                console.log(categoryName)
                firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId).where('keywords', 'array-contains-any', [categoryName.toLowerCase()]).get().then((querySnapshot) => {
                    $("#renderproductinfodata").html('');
                    if (querySnapshot.size === 0) {
                        document.getElementById('loadingMoreOption').classList.add('d-none');
                        return;
                    }
                    querySnapshot.forEach((doc) => {
                        renderProductsInfo(doc.id, doc.data(), querySnapshot.size);
                    })
                })
            }
        } else {
            document.getElementById(`category-${INDEX}`).classList.remove("bg-success", 'text-white');
            document.getElementById(`category-${INDEX}`).classList.add("bg-light", 'text-dark');
        }
    });
}

function renderProductsInfo(docId, data, size) {
    console.log(size)
    if (size === 0) {
        document.getElementById('loadingMoreOption').classList.add('d-none');
        return;
    }
    var thisIdAddedToCart = false;
    if (productCollection.length > 0) {
        const indexOfProduct = productCollection.findIndex(item => Object.keys(item)[0] === docId);
        if (indexOfProduct !== -1) {
            // console.log("Index of", docId, ":", indexOfProduct);
            thisIdAddedToCart = true;
        }
    }

    console.log(docId, data);

    const ImageCOll = !data.images ? [data.image] : data.images;

    $("#renderproductinfodata").append(`
        <div class="col- col-xl-3 col-lg-3 col-md-4 col-sm-6 card-products">
            <div id="${docId}-productinfo" class="card card-product shadow-sm rounded-0 position-relative" style="cursor: pointer; width: 100%; height: 100%;">
                <div style="position: absolute; top: -4px; right: 0;">
                    <span class="badge bg-success ${data.discount === 0 ? 'd-none' : ''} rounded-0 shadow-none border-0" disabled>
                        ${data.discount}% Off
                    </span>
                </div>
                <div class="product-image-res" onclick="clicktogetfullinfoOfproduct('${docId}')" onmouseover="showButtons( this, '${docId}' )" onmouseout="hideButtons( this, '${docId}' )">
                    <img id="${docId}-image-0" class="${docId}-image-0 card-img-top" style="width: 100%; height: 250px; object-fit: contain;"
                        src="${ImageCOll[0]}" alt="">
                    <img id="${docId}-image-1" class="${docId}-image-1 d-none card-img-top" style="width: 100%; height: 250px; object-fit: contain;"
                        src="${ImageCOll[1] ? ImageCOll[1] : ImageCOll[0]}"
                        alt="">
                </div>
                <div class="card-body text-center">
                    <div class="mb-4 d-flex align-items-center justify-content-center">
                         <div class="input-group w-50">
                             <button id="countMinus"
                                 class="btn btn-white border-success btn-sm rounded-0 shadow-none" disabled
                                 type="button" onclick="increaseCountOne('minus', '${docId}')">
                                 <i class="fas fa-minus"></i>
                             </button>
                             <input id="addToCartCountOne-${docId}"
                                 class="form-control text-center border-success form-control-sm rounded-0 shadow-none"
                                 type="text" value="1" />
                             <button id="countPlus"
                                 class="btn btn-white border-success btn-sm rounded-0 shadow-none"
                                 type="button" onclick="increaseCountOne('plus', '${docId}' )">
                                 <i class="fas fa-plus"></i>
                             </button>
                         </div>
                    </div>
                    <h6 onclick="clicktogetfullinfoOfproduct('${docId}')" class="product-name-trucut text-center" >${data.title}</h6>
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


function increaseCountOne(action, id) {
    var value = parseInt(document.getElementById(`addToCartCountOne-${id}`).value);
    var newValue;

    if (action === 'plus') {
        newValue = value + 1;
        document.getElementById("countMinus").disabled = false; 
    } else if (action === 'minus' && value > 1) {
        newValue = value - 1;
        if(newValue === 1){
        document.getElementById("countMinus").disabled = false; 
        }
    } else {
        document.getElementById("countMinus").disabled = true;
        return;
    }

    document.getElementById(`addToCartCountOne-${id}`).value = newValue;
}

function clicktogetfullinfoOfproduct(docid) {
    console.log(docid);
    window.location.href = `./product-info.html?shop_id=${userShopAuthId}/product_id=${docid}`;
}







