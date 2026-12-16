var CURRENT_PAGE = 'PRODUCTS';
var FilterCategory = [];

var FILTER_OPTIONS = {
    keywords: '',
    category: [],
    discountPrice: {
        from: '',
        to: ''
    },
    district: '',
    tahsil: '',
    village: '',
};

var lastVisible = null;

var CATEGORIES = ["All", "शेतमाल", "खत दुकान / कृषी सेवा केंद्र", "भाडेतत्वावर सेवा", "रोपवाटीका", "खते", "अवजारे व वाहने", "जमीन खरेदी विक्री", "पशू खरेदी विक्री", "बी-बियाणे खरेदी विक्री", "शेतीपूरक व्यवसाय", "कृषी पर्यटन केंद्र", "मजूर/कामगार/चिटबाॅय", "प्लंबर/वायरमन", "पशू चिकित्सक", "पोल्ट्री फार्म", "शेळी/मेंढीपालन", "दुग्धव्यवसाय", "शेतीविषयक सेवा", "कृषी प्रक्रीया उद्योग", "इतर व्यवसाय"];

var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId");

console.log(isLoggedIn, endUserDocumentId);

var ViewProductName = queryParams.productname;


var userShopDocumentId = '';
var categoryInfo = ['All'];

console.log(userShopAuthId);

var QUERY_SHOP_INFO = firebase.firestore().collection('Shops');
var QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId);

$(document).ready(function () {
    QUERY_SHOP_INFO.doc(userShopAuthId).get().then((doc) => {
        $("#renderproductinfodata").empty();
        userShopDocumentId = doc.id;
        document.querySelector('.shop_name').innerHTML = doc.data().shopName;
        document.getElementById('renderShopLogo').src = doc.data().shopLogo;
    }).then(() => {
        renderFlterData();
        renderFIlterPrice();
    }).then(() => {
        QUERY_SHOP_INFO = QUERY_SHOP_INFO.doc(userShopAuthId);
        renderContactUs(QUERY_SHOP_INFO);
        renderProductDataAsFilters();

    })

});


async function NextPage() {

    const querySnapshot = await QUERY_SHOP_PRODUCTS.startAfter(lastVisible).limit(12).get();
    if (querySnapshot.size === 0) {
        // alert("There is no data available");
        document.getElementById('loadingMoreOption').classList.add('d-none');
        return false;
    } else {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        document.getElementById('loadingMoreOption').classList.remove('d-none');
        // $("#renderproductinfodata").empty();
        querySnapshot.forEach((doc) => {
            renderProductsInfo(doc.id, doc.data());
        })
        setTimeout(() => {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            NextPage();
        }, 2000);
    }
}



function renderFlterData() {
    // renderFilterTheCategory
    $("#renderFilterTheCategory").html('')
    CATEGORIES.forEach((NAME, index) => {
        $("#renderFilterTheCategory").append(`
                ${index === 0 ?
                `<li class="nav-item mb-2">
                        <li class="nav-item d-flex align-items-center justify-content-start">
                            <input type="checkbox" style="width: 20px; height: 20px;" checked id="category-${index}" value="${NAME}" onchange="changeCategory(this.value , ${index})" />
                            <label for="category-${index}" class="" >${NAME}</label>
                        </li>
                    </li>` :
                `<li class="nav-item mb-2">
                        <li class="nav-item d-flex align-items-center justify-content-start">
                            <input type="checkbox" style="width: 20px; height: 20px;" id="category-${index}" value="${NAME}" onchange="changeCategory(this.value , ${index})" />
                            <label for="category-${index}" class="" >${NAME}</label>
                        </li>
                    </li>`
            }
            `)
    });

    fetch(`https://us-central1-ai-search-e7e28.cloudfunctions.net/api/get/allDistricts`).then((res) => {
        return res.json();
    }).then((data) => {
        // Initialize variables
        let selectedDist = '';
        let selectedTah = '';

        // Cache jQuery selectors
        const $dropdownDistricts = $('#dropdownDistricts');
        const $dropdownTahsil = $('#dropdowntahsil');
        const $dropdownVillage = $('#dropdownvillage');
        const $districtItems = $('#DistrictItems');
        const $tahsilItems = $('#TahsilItems');
        const $villageItems = $('#VillageItems');

        // Generate district buttons
        const districtButtons = data.map(dist => `<input type="button" class="dropdown-item" value="${dist.district}"/>`);
        $districtItems.append(districtButtons.join(""));

        // Event handler for district selection
        $districtItems.on('click', '.dropdown-item', function (e) {
            $dropdownDistricts.text(`${e.target.value}`).dropdown('toggle');
            selectedDist = e.target.value;
            FILTER_OPTIONS.district = e.target.value;
            $dropdownTahsil.text('Tahsil')
            $dropdownVillage.text('Village')
            FILTER_OPTIONS.tahsil = '';
            FILTER_OPTIONS.village = '';
            $dropdownTahsil.prop('disabled', false);
            ApplyFilters();

            // Generate tahsil buttons
            const selectedDistrictData = data.find(dist => dist.district === selectedDist);
            const tahsilButtons = selectedDistrictData.subDistricts.map(subDis => `<input type="button" class="dropdown-item" value="${subDis.subDistrict}"/>`);
            $tahsilItems.html(tahsilButtons.join(""));
        });

        // Event handler for tahsil selection
        $tahsilItems.on('click', '.dropdown-item', function (e) {
            $dropdownTahsil.text(`${e.target.value}`).dropdown('toggle');
            selectedTah = e.target.value;
            FILTER_OPTIONS.tahsil = e.target.value;
            $dropdownVillage.prop('disabled', false);
            ApplyFilters();

            // Generate village buttons
            const selectedTahsilData = data.find(dist => dist.district === selectedDist)
                .subDistricts.find(subDis => subDis.subDistrict === selectedTah);
            const villageButtons = selectedTahsilData.villages.map(village => `<input type="button" class="dropdown-item" value="${village}"/>`);
            $villageItems.html(villageButtons.join(""));
        });

        // Event handler for village selection
        $villageItems.on('click', '.dropdown-item', function (e) {
            $dropdownVillage.text(`${e.target.value}`).dropdown('toggle');
            FILTER_OPTIONS.village = e.target.value;
            ApplyFilters();
        });
        // Add input field for searching districts
        $('#searchDistricts').on('input', function () {
            const searchText = $(this).val().toLowerCase();
            const filteredDistricts = data.filter(dist => dist.district.toLowerCase().includes(searchText));
            const districtButtons = filteredDistricts.map(dist => `<input type="button" class="dropdown-item" value="${dist.district}"/>`);
            $districtItems.html(districtButtons.join(""));
        });

        // Add input field for searching tahsils
        $('#searchtahsil').on('input', function () {
            const searchText = $(this).val().toLowerCase();
            const selectedDistrictData = data.find(dist => dist.district === selectedDist);
            const filteredTahsils = selectedDistrictData.subDistricts.filter(subDis => subDis.subDistrict.toLowerCase().includes(searchText));
            const tahsilButtons = filteredTahsils.map(subDis => `<input type="button" class="dropdown-item" value="${subDis.subDistrict}"/>`);
            $tahsilItems.html(tahsilButtons.join(""));
        });

        // Add input field for searching villages
        $('#searchvillage').on('input', function () {
            const searchText = $(this).val().toLowerCase();
            const selectedTahsilData = data.find(dist => dist.district === selectedDist)
                .subDistricts.find(subDis => subDis.subDistrict === selectedTah);
            const filteredVillages = selectedTahsilData.villages.filter(village => village.toLowerCase().includes(searchText));
            const villageButtons = filteredVillages.map(village => `<input type="button" class="dropdown-item" value="${village}"/>`);
            $villageItems.html(villageButtons.join(""));
        });

    });

}

var lowerSlider = document.querySelector('#lower');
var upperSlider = document.querySelector('#upper');

document.querySelector('#two').innerHTML.split(' ')[1] = upperSlider.value;
document.querySelector('#one').innerHTML.split(' ')[1] = lowerSlider.value;

var lowerVal = parseInt(lowerSlider.value);
var upperVal = parseInt(upperSlider.value);

upperSlider.oninput = function () {
    lowerVal = parseInt(lowerSlider.value);
    upperVal = parseInt(upperSlider.value);
    if (upperVal < lowerVal + 4) {
        lowerSlider.value = upperVal - 4;
        if (lowerVal == lowerSlider.min) {
            upperSlider.value = 4;
        }
    }
    document.querySelector('#two').innerHTML = `₹ ${this.value}`
};

lowerSlider.oninput = function () {
    lowerVal = parseInt(lowerSlider.value);
    upperVal = parseInt(upperSlider.value);
    if (lowerVal > upperVal - 4) {
        upperSlider.value = lowerVal + 4;
        if (upperVal == upperSlider.max) {
            lowerSlider.value = parseInt(upperSlider.max) - 4;
        }
    }
    document.querySelector('#one').innerHTML = `₹ ${this.value}`
};


function clickToFilterPrice() {
    var PriceFrom = document.getElementById('one').innerHTML.split(' ')[1];
    var PriceTo = document.getElementById('two').innerHTML.split(' ')[1];

    FILTER_OPTIONS.discountPrice.from = PriceFrom;
    FILTER_OPTIONS.discountPrice.to = PriceTo;

    ApplyFilters();

}



function changeCategory(value, CheckID) {

    if (value === "All") {

        CATEGORIES.forEach((category, INDEX) => {
            document.getElementById(`category-${INDEX}`).checked = false;
        })
        document.getElementById(`category-0`).checked = true;
        FILTER_OPTIONS = {
            keywords: '',
            category: [],
            discountPrice: {
                from: '',
                to: ''
            },
            district: '',
            tahsil: '',
            village: '',
        }
    } else {
        document.getElementById(`category-0`).checked = false;

        if (document.getElementById(`category-${CheckID}`).checked) {
            if (FilterCategory.indexOf(value) === -1) {
                FILTER_OPTIONS.category.push(value);
            }
        } else {
            const index = FILTER_OPTIONS.category.indexOf(value);
            if (index !== -1) {
                FILTER_OPTIONS.category.splice(index, 1);
            }
        }
        if (FILTER_OPTIONS.category.length === 0) {
            CATEGORIES.forEach((category, INDEX) => {
                document.getElementById(`category-${INDEX}`).checked = false;
            })
            document.getElementById(`category-0`).checked = true;
        }
    }
    ApplyFilters();
}

function renderProductDataAsFilters() {
    if (ViewProductName !== ('' || undefined)) {
        FILTER_OPTIONS.keywords = ViewProductName;
        ApplyFilters();
    } else {
        QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId);
    }

    var ShopSize = 0;

    QUERY_SHOP_PRODUCTS.limit(12).get().then((shopCategoey) => {
        ShopSize = shopCategoey.size;
        lastVisible = shopCategoey.docs[shopCategoey.size - 1];
        document.getElementById('loadingMoreOption').classList.remove('d-none');
        $("#renderproductinfodata").empty();
        shopCategoey.forEach((doc) => {
            categoryInfo.push(doc.data().category);
            renderProductsInfo(doc.id, doc.data());
        })
    }).then(() => {
        console.log(ShopSize);

        setTimeout(() => {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            NextPage();
        }, 2000);
    })
}


function clickToRemoveFilterOptions(params) {
    console.log(params);

    if (params === 'keywords') {
        FILTER_OPTIONS.keywords = '';
    } else if (params === 'category') {
        FILTER_OPTIONS.category = [];
    } else if (params === 'discountPrice') {
        FILTER_OPTIONS.discountPrice.from = '';
        FILTER_OPTIONS.discountPrice.to = '';
        renderFIlterPrice();
    } else if (params === 'district') {
        FILTER_OPTIONS.district = '';
    } else if (params === 'tahsil') {
        FILTER_OPTIONS.tahsil = '';
    } else if (params === 'village') {
        FILTER_OPTIONS.village = '';
    }

    // Get the current URL
    var currentUrl = new URL(window.location.href);
    // console.log(currentUrl)
    var shopID = currentUrl.searchParams.get('shop_id');
    // console.log(shopID.split('/')[0])
    var newUrl = currentUrl.origin + currentUrl.pathname + '?shop_id=' + shopID.split('/')[0];
    // console.log(newUrl)
    history.replaceState({}, '', newUrl);

    ApplyFilters();

}

function ApplyFilters() {
    // Reset the query to the initial state
    QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId);

    $(".renderFilterOptions").empty();
    Object.keys(FILTER_OPTIONS).forEach((key) => {
        if (FILTER_OPTIONS[key] !== '') {
            document.getElementById('renderFilteredLoading').classList.remove('d-none');
            document.getElementById('showTOResetFilters').classList.remove('d-none');
            applyFilter(key, FILTER_OPTIONS[key]);
        }
    });


    var ShopSize = 0;



    // Fetch filtered products
    QUERY_SHOP_PRODUCTS.limit(12).get().then((shopCategoey) => {
        lastVisible = shopCategoey.docs[shopCategoey.size - 1];
        ShopSize = shopCategoey.size;
        document.getElementById('loadingMoreOption').classList.remove('d-none');
        $("#renderproductinfodata").empty();
        shopCategoey.forEach((doc) => {
            categoryInfo.push(doc.data().category);
            renderProductsInfo(doc.id, doc.data());
        });
    }).then(() => {
        console.log(ShopSize);
        setTimeout(() => {
            document.getElementById('loadingMoreOption').classList.add('d-none');
            document.getElementById('renderFilteredLoading').classList.add('d-none');
            NextPage();
        }, 2000);
    });
}

function applyFilter(key, value) {
    switch (key) {
        case 'keywords':
            QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where('keywords', 'array-contains', value);
            break;
        case 'category':
            if (value.length > 0) {
                QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where(key, 'in', value);
            }
            break;
        case 'discountPrice':
            if (value.from !== '' && value.to !== '') {
                console.log(key, value)
                QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where('nextPrice', '>=', Number(value.from))
                    .where('nextPrice', '<=', Number(value.to));
            }
            break;
        default:
            QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where(key, '==', value);
    }

    if (value.from !== '' && value.to !== '' && value.length !== 0 && key === 'discountPrice') {
        // Append filter button to UI
        $(".renderFilterOptions").append(`
            <button type="button" class="position-relative mx-2 btn btn-light shadow-sm border-0 rounded-1 btn-sm" style="padding-top: 3px; padding-bottom: 3px;  padding-left: 20px; padding-right: 15px;">
            Price : ₹ ${value.from} - ₹ ${value.to} <span style="position: absolute; top: 5px; left: -10px;"  class="badge bg-danger p-1 rounded-3"  onclick="clickToRemoveFilterOptions('discountPrice')"> <i class="fas fa-xmark fa-lg text-white "></i> </span>
            </button>
        `);
    } else if (value !== '' && value.length !== 0 && key !== 'discountPrice') {
        // Append filter button to UI for other filters
        $(".renderFilterOptions").append(`
            <button type="button" class="position-relative mx-2 btn btn-light shadow-sm border-0 rounded-1 btn-sm" style="padding-top: 3px; padding-bottom: 3px;  padding-left: 20px; padding-right: 15px;">
            ${key} : ${value} <span style="position: absolute; top: 5px; left: -10px;"  class="badge bg-danger p-1 rounded-3 ${key === 'keywords' ? '' : 'd-none'}"  onclick="clickToRemoveFilterOptions('${key}')"> <i class="fas fa-xmark fa-lg text-white "></i> </span>
            </button>
        `);
    }
}


// function applyFilter(key, value) {
//     switch (key) {
//         case 'keywords':
//             QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where('keywords', 'array-contains', value);
//             break;
//         case 'category':
//             if (value.length > 0) {
//                 QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where(key, 'in', value);
//             }
//             break;
//         case 'discountPrice':
//             if (value.from !== '' && value.to !== '') {
//                 console.log(value)
//                 QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where('discountPrice', '>=', value.from)
//                     .where('discountPrice', '<=', value.to);
//             }
//             break;
//         default:
//             QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where(key, '==', value);
//     }


//     if (value.from !== '' && value.to !== '' && value.length !== 0) {
//         // Append filter button to UI
//         $(".renderFilterOptions").append(`
//             <button type="button" class="position-relative mx-2 btn btn-light shadow-sm border-0 rounded-1 btn-sm" style="padding-top: 3px; padding-bottom: 3px;  padding-left: 20px; padding-right: 15px;">
//             ${key === 'discountPrice' ? `Price : ₹ ${value.from} - ₹ ${value.to}` : `${key} : ${value}`} <span style="position: absolute; top: 5px; left: -10px;"  class="badge bg-danger p-1 rounded-3 ${key === 'keywords' ? '' : 'd-none'}"  onclick="clickToRemoveFilterOptions('${key === 'discountPrice' ? 'discountPrice' : key}')" > <i class="fas fa-xmark fa-lg text-white "></i> </span>
//             </button>
//         `);
//     }

// }


// function ApplyFilters() {

//     QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId);
//     $(".renderFilterOptions").html('');
//     Object.keys(FILTER_OPTIONS).forEach((key) => {
//         console.log(FILTER_OPTIONS[key])
//         if (FILTER_OPTIONS[key] !== '') {
//             document.getElementById('renderFilteredLoading').classList.remove('d-none');
//             document.getElementById('showTOResetFilters').classList.remove('d-none');
//             if (key === 'keywords') {
//                 QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where('keywords', 'array-contains', ViewProductName);
//                 $(".renderFilterOptions").append(`
//                     <button type="button" class="position-relative mx-2 btn btn-light shadow-sm border-0 rounded-1 btn-sm" style="padding-top: 3px; padding-bottom: 3px;  padding-left: 20px; padding-right: 15px;">
//                         ${FILTER_OPTIONS[key]} <span style="position: absolute; top: 5px; left: -10px;"  class="badge bg-danger p-1 rounded-3"  onclick="clickToRemoveFilterOptions('${key}')" > <i class="fas fa-xmark fa-lg text-white "></i> </span>
//                     </button>
//                 `);
//             } else if (key === 'category') {
//                 if (FILTER_OPTIONS.category.length > 0) {
//                     QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where(key, 'in', FILTER_OPTIONS[key]);
//                     $(".renderFilterOptions").append(`
//                         <button type="button" class="position-relative mx-2 btn btn-light shadow-sm border-0 rounded-1 btn-sm" style="padding-top: 3px; padding-bottom: 3px;  padding-left: 20px; padding-right: 15px;">
//                             ${FILTER_OPTIONS[key]} <span style="position: absolute; top: 5px; left: -10px;"  class="badge bg-danger p-1 rounded-3"  onclick="clickToRemoveFilterOptions('${key}')" > <i class="fas fa-xmark fa-lg text-white "></i> </span>
//                         </button>
//                     `);
//                 }
//             }
//             else {
//                 QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where(key, '==', FILTER_OPTIONS[key]);
//                 $(".renderFilterOptions").append(`
//                     <button type="button" class="position-relative mx-2 btn btn-light shadow-sm border-0 rounded-1 btn-sm" style="padding-top: 3px; padding-bottom: 3px;  padding-left: 20px; padding-right: 15px;">
//                         ${FILTER_OPTIONS[key]} <span style="position: absolute; top: 5px; left: -10px;"  class="badge bg-danger p-1 rounded-3"  onclick="clickToRemoveFilterOptions('${key}')" > <i class="fas fa-xmark fa-lg text-white "></i> </span>
//                     </button>
//                 `);
//             }
//         } else if (typeof FILTER_OPTIONS[key] === 'object') {
//             if (FILTER_OPTIONS[key].from !== '' && FILTER_OPTIONS[key].to !== '') {
//                 if (key === 'discountPrice') {
//                     if (FILTER_OPTIONS[key].from !== '' && FILTER_OPTIONS[key].to !== '') {
//                         QUERY_SHOP_PRODUCTS = QUERY_SHOP_PRODUCTS.where(key, '>=', FILTER_OPTIONS[key].from)
//                             .where(key, '<=', FILTER_OPTIONS[key].to);
//                         $(".renderFilterOptions").append(`
//                                 <button type="button" class="position-relative mx-2 btn btn-light shadow-sm border-0 rounded-1 btn-sm" style="padding-top: 3px; padding-bottom: 3px;  padding-left: 20px; padding-right: 15px;">
//                                     ${key} <span style="position: absolute; top: 5px; left: -10px;"  class="badge bg-danger p-1 rounded-3"  onclick="clickToRemoveFilterOptions('${key}')" > <i class="fas fa-xmark fa-lg text-white "></i> </span>
//                                 </button>
//                             `);
//                     }
//                 }
//             }
//         } else {
//             QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId);
//         }
//     })

//     QUERY_SHOP_PRODUCTS.limit(10).get().then((shopCategoey) => {
//         lastVisible = shopCategoey.docs[shopCategoey.size - 1];
//         $("#renderproductinfodata").empty();
//         shopCategoey.forEach((doc) => {
//             categoryInfo.push(doc.data().category);
//             renderProductsInfo(doc.id, doc.data());
//         })
//     }).then(() => {
//         document.getElementById('renderFilteredLoading').classList.add('d-none');
//     })

// }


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



function showButtons(card, docId) {
    // console.log(docId)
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

    $("#renderproductinfodata").append(`
        <div class="col-6 col-xl-3 col-lg-3 col-md-4 col-sm-6 card-products">
            <div id="${docId}-productinfo" class="card card-product shadow-sm rounded-0 position-relative" style="cursor: pointer;">
                <div style="position: absolute; top: -4px; right: 0;">
                    <span class="badge ${data.discount === 0 ? 'd-none' : ''} bg-success rounded-0 shadow-none border-0" disabled>
                        ${data.discount}% Off
                    </span>
                </div>
                <div class="product-image-res" onclick="clicktogetfullinfoOfproduct('${docId}')" onmouseover="showButtons( this, '${docId}' )" onmouseout="hideButtons( this, '${docId}' )">
                    <img id="${docId}-image-0" style="width: 100%; height: 250px; object-fit: contain;" class="${docId}-image-0 card-img-top"
                        src="${ImageCOll[0]}" alt="">
                    <img id="${docId}-image-1" style="width: 100%; height: 250px; object-fit: contain;" class="${docId}-image-1 d-none card-img-top"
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
    var quantity = parseInt(document.getElementById(`addToCartCountOne-${docid}`).value);
    window.location.href = `./product-info.html?shop_id=${userShopAuthId}/product_id=${docid}/quantity=${quantity}`;
}


function showTOResetFilters() {

    FILTER_OPTIONS.keywords = '';
    FILTER_OPTIONS.category = [];
    FILTER_OPTIONS.discountPrice.from = '';
    FILTER_OPTIONS.discountPrice.to = '';
    FILTER_OPTIONS.district = '';
    FILTER_OPTIONS.tahsil = '';
    FILTER_OPTIONS.village = '';

    changeCategory('All');
    document.getElementById('dropdownDistricts').innerHTML = 'Districts';
    document.getElementById('dropdowntahsil').innerHTML = 'Tahsil';
    document.getElementById('dropdownvillage').innerHTML = 'Village';
    renderFIlterPrice();
    $("#renderproductinfodata").empty();
    QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId);
    renderProductDataAsFilters();
}


function renderFIlterPrice() {
    firebase.firestore().collection('ECommerce').limit(1).orderBy("nextPrice", "asc").where('shopID', '==', userShopAuthId).get().then((snapshot) => {
        snapshot.forEach((doc) => {
            console.log(doc.data().nextPrice);
            document.getElementById('lower').min = Number(doc.data().nextPrice);
            document.getElementById('lower').value = doc.data().nextPrice;
            document.getElementById('upper').min = Number(doc.data().nextPrice);
            document.getElementById('one').innerHTML = `₹ ${doc.data().nextPrice}`;
        })
    }).then(() => {
        firebase.firestore().collection('ECommerce').limit(1).orderBy("nextPrice", "desc").where('shopID', '==', userShopAuthId).get().then((snapshot) => {
            snapshot.forEach((doc) => {
                console.log(doc.data().nextPrice);
                document.getElementById('upper').max = Number(doc.data().nextPrice);
                document.getElementById('lower').max = Number(doc.data().nextPrice);
                document.getElementById('upper').value = (doc.data().nextPrice);
                document.getElementById('two').innerHTML = `₹ ${doc.data().nextPrice}`;
            })
        })
    })
}

