


var pagestatus = 0;
var paginationindex = 0;
var originalcollection = [];
var tempcollection = [];
var serNo = 0;
var lastvisible;
var NextBt = document.getElementById("next");

var query = firebase.firestore().collection('HKSProducts').orderBy('date', 'desc');

function rendercardata() {
    originalcollection = [];
    tempcollection = [];
    serNo = 0;
    lastvisible;
    $("#renderProductsInfo").html('');
    query.limit(12).get().then((querySnapshot) => {
        lastvisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcollection.push({
                serNo: ++serNo,
                docid: doc.id,
                ...doc.data()
            });
        })
    }).then(() => {
        originalcollection[pagestatus] = tempcollection;
        if (tempcollection.length <= 0) {
            document.getElementById('loadingProgress').classList.remove('d-none');
            document.getElementById('productCardsDiv').classList.add('d-none');
            NextBt.classList.add('d-none');
            $("#renderProductsInfo").append(`
                <div class="text-center m-auto">
                    <lottie-player src="https://assets4.lottiefiles.com/packages/lf20_TenFHC0Jlx.json" background="transparent" speed="1" style="margin: auto; width: 300px; height: 300px;" loop autoplay></lottie-player>
                </div>
            `);
        } else {
            document.getElementById('loadingProgress').classList.add('d-none');
            document.getElementById('productCardsDiv').classList.remove('d-none');
            NextBt.classList.remove('d-none');
            renderCards(originalcollection, pagestatus);
        }
    }).then(() => {
    })
}
rendercardata();

function renderCards(originalCollection, status) {
    if (typeof originalCollection !== 'object' || !originalCollection.hasOwnProperty(status)) {
        console.error('Invalid parameters.');
        return;
    }

    const collectionData = originalCollection[status];

    if (!Array.isArray(collectionData) || collectionData.length === 0) {
        console.error('No data to render.');
        return;
    }

    collectionData.forEach((item, index) => {

        $("#renderProductsInfo").append(`
        <div class="col-12 col-lg-4 col-xl-3 col-md-4 col-sm-6" id="${item.docid}-update_delete">
            <div class="card border-secondary shadow-sm rounded-0">
                <div id="data_${item.docid}" class="carousel slide bg-may" data-bs-ride="carousel">
                    <ol class="carousel-indicators">
                        ${item.images.map((img, index) => `
                            <li data-bs-target="#data_${item.docid}" data-bs-slide-to="${index}" class="dots ${index === 0 ? 'active' : ''}"></li>
                        `).join('')}
                    </ol>
                    <div class="carousel-inner m-2">
                        ${item.images.map((img, index) => `
                            <div class="carousel-item ${index === 0 ? 'active' : ''}" data-bs-interval="${index === 0 ? '3000' : '1000'}">
                                <img src="${img}" style="width: 100%; height: 150px; object-fit:contain; mix-blend-mode: multiply; filter: contrast(1.05);" alt="${index}">
                            </div>
                        `).join('')}
                    </div>
                </div>
                <div class="card-body mt-1" style="font-size: 12px"> 
                    <h6 class="card-title text-center elliptical-name" id="${item.docid}"><i>${item.name}</i></h6> 
                    <h6 class="card-title text-center" id="${item.docid}"><i> &#8377; ${item.price}.00</i></h6> 
                </div>
                <div class="card-footer border-0 shadow-none bg-transparent p-0 m-0">
                    <button type="button" onclick="editProduct('${item.docid}')" class="btn btn-primary m-1 shadow-none btn-sm" data-bs-toggle='modal' data-bs-target='#update-products'>
                        <i class="fas fa-pen fa-sm" ></i>
                    </button>  
                    <button type="button" onclick="deleteProduct('${item.docid}')" class="btn btn-sm btn-danger m-1 shadow-none">
                        <i class="fas fa-trash fa-sm" ></i>
                    </button>  
                    <div style="position: absolute; bottom: -10px; right: 10px;">
                        <p style="font-size: 10px; color: green;">${moment(item.date.toDate()).format('MMMM Do YYYY, h:mm:ss a')}</p>
                    </div>
                </div>
            </div>
        </div>
      `);
    });
    // Auto slide functionality
    $('.carousel').carousel({
        interval: 1000 // Adjust interval as needed
    });
}

async function nextPage() {
    tempcollection = [];

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;

        const querySnapshot = await query.startAfter(lastvisible).limit(12).get();
        if (querySnapshot.size === 0) {
            NextBt.disabled = true;
            swal("There is no data available");
            console.log(originalcollection)
        } else {
            // renderCardData.innerHTML = '';
            lastvisible = querySnapshot.docs[querySnapshot.size - 1];

            querySnapshot.forEach((doc) => {
                tempcollection.push({
                    serNo: ++serNo,
                    docid: doc.id,
                    ...doc.data()
                });
            })

            originalcollection[pagestatus] = tempcollection;
            renderCards(originalcollection, pagestatus);
            console.log(originalcollection)
        }

    }

}

function deleteProduct(id) {
    console.log(id);
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this Product",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("HKSProducts").doc(id).delete()
            .then(function () {
                $("#update-product").modal('hide');
                document.getElementById(`${id}-update_delete`).remove();
                swal("Successfull", "Product Deleted ", "success");
            })

    })
}

var comboQuantityArray = [];
var SearchChips = [];
var ProductImageCollection = [];
function createKeywords(inputStrings) {
    const result = [];
    inputStrings.forEach(str => {
        const lowercaseName = str.toLowerCase();
        for (let i = 1; i <= lowercaseName.length; i++) {
            result.push(lowercaseName.slice(0, i));
        }
        // Generate substrings for each individual word
        const words = lowercaseName.split(' ');
        for (let i = 0; i < words.length; i++) {
            const word = words[i];
            for (let j = 1; j <= word.length; j++) {
                result.push(word.slice(0, j));
            }
        }

    });

    return result;
}

function clickToAddComboQuantity() {
    var quantityCombo = document.getElementById('quantityCombo').value;
    var quantityDiscount = document.getElementById('quantityDiscount').value;

    if (quantityCombo !== '' && quantityDiscount !== '') {
        var numCombo = Number(quantityCombo);
        var numDiscount = Number(quantityDiscount);

        if (numCombo > 0 && numDiscount < 100) {
            comboQuantityArray.push({
                quantity: numCombo,
                discount: numDiscount
            });
            renderTableComboQuantity(comboQuantityArray);
            document.getElementById('quantityCombo').focus()
            document.getElementById('quantityCombo').value = '';
            document.getElementById('quantityDiscount').value = '';
        } else {
            if (numCombo <= 0) {
                swal("Please enter a valid quantity");
            }
            if (numDiscount < 0 || numDiscount > 100) {
                swal("Discount should be between 0 and 100");
            }
        }
    } else {
        swal("Please fill both quantity and discount");
    }
}
// Function to handle input events on quantity and discount fields
function handleInputEvent(event) {
    var inputValue = event.target.value;

    // Check if the input value is not a number
    if (isNaN(inputValue)) {
        // If it's not a number, show an alert
        swal("Please enter a valid number");
        // Remove non-numeric characters from the input value
        event.target.value = inputValue.replace(/[^\d]/g, '');
    }
}
function renderTableComboQuantity(comboQuantityArray) {
    if (comboQuantityArray.length !== 0) {
        document.getElementById('renderTableOfCombo').classList.remove('d-none');
    } else {
        document.getElementById('renderTableOfCombo').classList.add('d-none');
    }
    var renderElement = document.getElementById('renderComboQuantityDiscount');
    renderElement.innerHTML = '';

    comboQuantityArray.forEach((data, index) => {
        var row = document.createElement('tr');
        row.id = `${index}-row`;
        row.innerHTML = `
            <td>${data.quantity}</td>
            <td>${data.discount}</td>
            <td>
                <button type="button" class="btn btn-sm border-0 shadow-none p-0 rounded-0" onclick="clickToRemoveItemOfComboQuantity(${index})">
                    <i class="fas fa-xmark fa-sm p-1"></i>
                </button>
            </td>
        `;
        renderElement.appendChild(row);
    });
}

function clickToRemoveItemOfComboQuantity(index) {
    comboQuantityArray.splice(index, 1);
    renderTableComboQuantity(comboQuantityArray);
}

function uploadProducts(inputField, iconLoading) {
    var input = document.getElementById(inputField);
    var files = input.files;
    $('#scroll-pimages-chips').empty();
    document.getElementById(iconLoading).innerHTML = '<i class="fas fa-spinner fa-spin mx-2" ></i> Uploading..';
    if (files.length >= 5) {
        console.log(files.length);
        swal('You may upload up to five product images.');
        ProductImageCollection = [];
        renderImages(ProductImageCollection);
        document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
        return;
    } else {

        for (let i = 0; i < files.length; i++) {
            const file = files[i];
            // Check if file is an image
            if (!file.type.startsWith('image/')) {
                swal('File is not an image');
                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
                continue;
            }
            // Check file size
            if (file.size > 1024 * 1024) {
                swal('File size exceeds 1MB limit');
                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
                continue;
            }
            // Upload file to Firebase Storage
            const storageRef = firebase.storage().ref();
            const imageRef = storageRef.child('HKSProducts/' + file.name);
            const uploadTask = imageRef.put(file);

            uploadTask.then((snapshot) => {
                snapshot.ref.getDownloadURL().then((downloadURL) => {
                    ProductImageCollection.push(downloadURL);
                    renderImages(ProductImageCollection)
                });

                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
            }).catch((error) => {
                document.getElementById(iconLoading).innerHTML = '<i class="fas fas fa-cloud-upload-alt mx-2" ></i> Upload Products';
                swal('Error uploading image:', error.message);
            });
        }
    }

}
function renderImages(ProductImageCollection) {
    $('#scroll-pimages-chips').empty();

    if (ProductImageCollection.length === 0) {
        document.getElementById("scroll-pimages-chips").classList.add(`d-none`);
        document.getElementById("scroll-pimages").classList.add(`d-none`);
    } else {
        document.getElementById("scroll-pimages").classList.remove(`d-none`);
        document.getElementById("scroll-pimages-chips").classList.remove(`d-none`);
    }
    ProductImageCollection.forEach((downloadURL, index) => {
        $('#scroll-pimages-chips').append(`
            <div class="mx-2" style="position:relative;" >
                <img style="width: 125px; height: 125px; border-radius: 1px; object-fit: cover; border: 1px solid black; padding: 5px;"
                    src="${downloadURL}"
                    alt="">
                <button onclick="clickToRemoveImage(${index})" type="button" class="btn btn-danger btn-sm p-0 shadow-lg " style="position: absolute; width: 25px; height: 25px;  top: -10px; right: -10px; border-radius: 1px;">
                    <i class="text-white fas fa-xmark p-1" style="font-size: 15px; font-weight: 900;"></i>
                </button>
            </div>
        `);
    })
}
function clickToRemoveImage(index) {
    ProductImageCollection.splice(index, 1);
    renderImages(ProductImageCollection)
}

const productImagesScroll = document.getElementById('scroll-pimages-chips');

function scrollProductImages(scrollAmount) {
    productImagesScroll.scrollBy({ left: scrollAmount, behavior: 'smooth' });
}


function clickToAddChip() {
    if ($("#searchInput").val() !== '') {
        makeChip($("#searchInput").val());
    }

    document.getElementById("searchInput").focus();
    $("#searchInput").val('')
}
var chipAddition = '<button aria-label="remove this chip"><i class="fa-solid fa-xmark"></i></button>';

$(document).ready(function () {
    //   updateLimiter();

    $('div.chips_input > div.inner').click(function () {
        $(this).find('input').focus();
    });

    $('div.chips_input > div.inner > input').keydown(function (e) {
        if (e.which == 13 || e.which == 9 || e.which == 188) {
            e.preventDefault();

            var value = $(this).val();

            if (e.which == 188) {
                value = value.substring(0, value.length - 1)
            }

            var matches = 0;
            $('div.chips_input > div.inner > span').each(function () {
                var other = $(this).html().substring(0, $(this).html().length - chipAddition.length);
                // console.log(other, escapeHtml(value));
                if (other.replaceAll(' ', '') == escapeHtml(value.replaceAll(' ', ''))) {
                    matches++;
                }
            });


            if (matches == 0 && value.replace(/\s/g, '').length > 0) {
                if ($('div.chips_input').attr('data-limit') !== 'undefined' && $('div.chips_input').attr('data-limit') !== false && $('div.chips_input > div.inner > span').length != $('div.chips_input').attr('data-limit')) {
                    makeChip($(this).val());
                }
            }
            $(this).val('');
        } else if (e.which == 8 && $(this).val().length == 0) {
            $('div.chips_input > div.inner > span:last-of-type').remove();
            //   updateLimiter();
        }
    });

    $(document).on('click', 'div.chips_input > div.inner > span > button', function () {
        $(this).parent().remove();
        var removedChip = $(this).parent().text().trim();
        var removedChipIndex = SearchChips.indexOf(removedChip);

        if (removedChipIndex !== -1) {
            SearchChips.splice(removedChipIndex, 1);
        } else {
            console.log("Chip not found in the array:", removedChip);
        }
    });
});


function makeChip(string) {
    if (!SearchChips.includes(string)) {
        SearchChips.push(string);
    }
    
    $('div.chips_input > div.inner > input').before('<span class="chip">' + escapeHtml(string) + chipAddition + '</span>');
    //   updateLimiter();
}

function getChips() {
    var result = '';
    $('div.chips_input > div.inner > span').each(function () {
        result = result + '' + $(this).html() + ', ';
    });
    var result = result.substring(0, result.length - 2); // crop comma
    return result;
}


function escapeHtml(unsafe) {
    return unsafe
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}



var PRODUCTDOCUMENTID;
var productUploadeddate;
function editProduct(id) {
    PRODUCTDOCUMENTID = id;

    comboQuantityArray = [];
    SearchChips = [];
    $('.inner > span.chip').remove();
    $('#renderComboQuantityDiscount > tr').remove();
    ProductImageCollection = [];
    var productName = document.getElementById('productName');
    var productDesc = document.getElementById('productDesc');
    var productPrice = document.getElementById('productPrice');
    var productWeight = document.getElementById('productWeight');

    firebase.firestore().collection("HKSProducts").doc(PRODUCTDOCUMENTID).get().then((doc) => {
        console.log(doc.data().productStatus);
        // Assume doc.data().productStatus holds the value retrieved from Firestore

        var productStatus = doc.data().productStatus ? doc.data().productStatus : 'In Stock';
 
        var switchInStock = document.getElementById('switchInStock');
        var switchOutStock = document.getElementById('switchOutStock');

        if (productStatus === "In Stock") {
            switchInStock.checked = true;
        } else if (productStatus === "Out of Stock") {
            switchOutStock.checked = true;
        }


        productName.value = doc.data().name;
        productDesc.value = doc.data().description;
        productPrice.value = doc.data().price;
        productWeight.value = doc.data().weight.split('/')[0];
        comboQuantityArray = doc.data().comboQunatity;
        renderTableComboQuantity(comboQuantityArray);
        SearchChips = doc.data().keywordChips;
        SearchChips.forEach((string) => {
            makeChip(string)
        })
        ProductImageCollection = doc.data().images;
        renderImages(ProductImageCollection);
        productUploadeddate = moment(doc.data().date.toDate()).format('MMMM Do YYYY, h:mm:ss a');
    })
    console.log(PRODUCTDOCUMENTID);
    $("input[name='switchPlan']").on('change', function () {
        console.log($(this).val());
        firebase.firestore().collection("HKSProducts").doc(PRODUCTDOCUMENTID).update({
            productStatus: $(this).val()
        }).then(() => {
            console.log('Updated...')
        })
    });

    // $("#switchOutStock").on('change', function () {
    //     console.log($(this).val());
    //     firebase.firestore().collection("HKSProducts").doc(PRODUCTDOCUMENTID).update({
    //         productStatus: $(this).val()
    //     }).then(() => {
    //         console.log('Updated...')
    //     })
    // });

}


function clickToUpdateProduct(id) {
    var productName = document.getElementById('productName').value;
    var productDesc = document.getElementById('productDesc').value;
    var productPrice = document.getElementById('productPrice').value;
    var productWeight = document.getElementById('productWeight').value;

    if (productName !== '' && productDesc !== '' && productPrice !== '' && productWeight !== '' && ProductImageCollection.length !== 0 && comboQuantityArray.length !== 0) {
        document.getElementById(id).innerHTML = `Uploading <i class="fas fa-spinner fa-spin"></i>`;
        const KEYWORDS = createKeywords([...[productName], ...SearchChips])
        var UpdatedData = {
            name: productName,
            description: productDesc,
            price: productPrice,
            comboQunatity: comboQuantityArray,
            images: ProductImageCollection,
            keywords: KEYWORDS,
            weight: `${productWeight}/gm`,
            keywordChips: SearchChips,
        }
        firebase.firestore().collection("HKSProducts").doc(PRODUCTDOCUMENTID).update(UpdatedData).then(() => {
            $(`#${PRODUCTDOCUMENTID}-update_delete`).empty('').append(` 
                <div class="card border-secondary shadow-sm rounded-0">
                    <div id="data_${PRODUCTDOCUMENTID}" class="carousel slide bg-may" data-bs-ride="carousel">
                        <ol class="carousel-indicators">
                            ${UpdatedData.images.map((img, index) => `
                                <li data-bs-target="#data_${PRODUCTDOCUMENTID}" data-bs-slide-to="${index}" class="dots ${index === 0 ? 'active' : ''}"></li>
                            `).join('')}
                        </ol>
                        <div class="carousel-inner m-2">
                            ${UpdatedData.images.map((img, index) => `
                                <div class="carousel-item ${index === 0 ? 'active' : ''}" data-bs-interval="${index === 0 ? '3000' : '1000'}">
                                    <img src="${img}" style="width: 100%; height: 150px; object-fit:contain; mix-blend-mode: multiply; filter: contrast(1.05);" alt="${index}">
                                </div>
                            `).join('')}
                        </div>
                    </div>
                    <div class="card-body mt-1" style="font-size: 12px"> 
                        <h6 class="card-title text-center elliptical-name" id="${PRODUCTDOCUMENTID}"><i>${UpdatedData.name}</i></h6> 
                        <h6 class="card-title text-center" id="${PRODUCTDOCUMENTID}"><i> &#8377; ${UpdatedData.price}.00</i></h6> 
                    </div>
                    <div class="card-footer border-0 shadow-none bg-transparent p-0 m-0">
                        <button type="button" onclick="editProduct('${PRODUCTDOCUMENTID}')" class="btn btn-primary m-1 shadow-none btn-sm" data-bs-toggle='modal' data-bs-target='#update-products'>
                            <i class="fas fa-pen fa-sm" ></i>
                        </button>  
                        <button type="button" onclick="deleteProduct('${PRODUCTDOCUMENTID}')" class="btn btn-sm btn-danger m-1 shadow-none">
                            <i class="fas fa-trash fa-sm" ></i>
                        </button>  
                        <div style="position: absolute; bottom: -10px; right: 10px;">
                            <p style="font-size: 10px; color: green;">${productUploadeddate}</p>
                        </div>
                    </div>
                </div>
                `);
            $('.carousel').carousel({
                interval: 1000 // Adjust interval as needed
            });
        }).then(() => {
            swal("Successfully....!", "Product updated successfully....", 'success').then(() => {
                $("#update-products").modal('hide')
                document.getElementById('productName').value = '';
                document.getElementById('productDesc').value = '';
                document.getElementById('productPrice').value = '';
                document.getElementById('productWeight').value = '';
                comboQuantityArray = [];
                ProductImageCollection = [];
                SearchChips = [];
                $('.inner > span.chip').remove();
                $('#renderComboQuantityDiscount > tr').remove();
                document.getElementById('renderTableOfCombo').classList.add('d-none');
                document.getElementById('scroll-pimages-chips').classList.add('d-none');
                document.getElementById('scroll-pimages-chips').innerHTML = '';
                document.getElementById(id).innerHTML = `Update Product <i class="fas fa-arrow-right mx-2"></i>`;
            })
        })
    } else {
        document.getElementById(id).innerHTML = `Update Product <i class="fas fa-arrow-right mx-2"></i>`;
        swal(comboQuantityArray.length === 0 ? "Please enter a combo quantity and discount." : "");
        swal(ProductImageCollection.length === 0 ? "Please enter a price for the product." : "");
        swal(productWeight === '' ? "Please enter a Weight for the product." : "");
        swal(productPrice === '' ? "Please enter a Price for the product." : "");
        swal(productDesc === '' ? "Please enter a desc for the product." : "");
        swal(productName === '' ? "Please enter a name for the product." : "");
    }
}


$("#searchProducts").on('keydown', function (event) {
    if (event.key === 'Enter' || event.keyCode === 13) {
        clickToSearchProduct('searchProducts');
    }
})

function clickToSearchProduct(searchProducts) {
    tempcollection = [];
    originalcollection = [];
    pagestatus = 0;
    paginationindex = 0;

    document.getElementById('loadingProgress').classList.add('d-none');
    document.getElementById('productCardsDiv').classList.remove('d-none');
    var inputValue = document.getElementById(searchProducts).value;
    console.log(inputValue.toLowerCase())
    $("#renderProductsInfo").empty('');
    query.limit(12).where('keywords', 'array-contains', inputValue.toLowerCase()).get().then((querySnapshot) => {
        lastvisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcollection.push({
                serNo: ++serNo,
                docid: doc.id,
                ...doc.data()
            });
        })
    }).then(() => {
        originalcollection[pagestatus] = tempcollection;

        if (tempcollection.length <= 0) {
            NextBt.classList.add('d-none');
            $("#renderProductsInfo").append(`
                <div class="text-center m-auto">
                    <lottie-player src="https://assets4.lottiefiles.com/packages/lf20_TenFHC0Jlx.json" background="transparent" speed="1" style="margin: auto; width: 300px; height: 300px;" loop autoplay></lottie-player>
                </div>
            `);
        } else {
            NextBt.classList.remove('d-none');
            renderCards(originalcollection, pagestatus);
        }
    })
}

function clickToreset() {
    $("#searchProducts").val('');
    rendercardata();
}