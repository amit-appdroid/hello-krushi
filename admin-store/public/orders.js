


var pagestatus = 0;
var paginationindex = 0;
var originalcollection = [];
var tempcollection = [];
var serNo = 0;
var lastvisible;
var NextBt = document.getElementById("next");

var query = firebase.firestore().collection('HKSOrders').orderBy('date', 'desc');

function rendercardata() {
    pagestatus = 0;
    paginationindex = 0;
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
            document.getElementById('loadingProgress').classList.add('d-none');
            document.getElementById('productCardsDiv').classList.remove('d-none');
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
        <div class="col-12 col-lg-4 col-xl-3 col-md-6 col-sm-6" id="${item.docid}-update_delete">
            <div class="card border-secondary shadow-sm rounded-0" style="cursor: pointer;">
                <div class="card-header border-0 shadow-none bg-transparent d-flex align-items-center justify-content-between p-1 m-0">
                    <button type="button" onclick="deleteProduct('${item.docid}')" class="btn btn-sm btn-danger shadow-none">
                        <i class="fas fa-trash fa-sm" ></i>
                    </button>   
                    <div class="text-end me-2 mt-1">
                        <p style="font-size: 10px; color: green;">${moment(item.date.toDate()).format('MMMM Do YYYY, h:mm:ss a')}</p>
                    </div>
                </div>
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
                <div class="card-body mt-1" style="font-size: 10px"> 
                    <h6 class="card-title text-start elliptical-name" id="${item.docid}"> ${item.name}</h6> 
                    <div class="card-title text-start" id="${item.docid}"> <strong>Payment Price :</strong>  &#8377; ${item.productPayPrice}.00 </div> 
                    <div class="card-title text-start" id="${item.docid}-trackstatus">
                        <strong>Track Status :</strong>
                        <span class="badge p-1 rounded-1 
                            ${item.orderStatus === 'Cancelled' ? 'text-bg-danger' :
                (item.orderStatus === 'Completed' ? 'text-bg-success' : 'text-bg-warning')}">
                            ${item.orderStatus}
                        </span>
                    </div>
                    <div class="mt-2">
                        <strong>Payment Mode :</strong> ${item.mode}
                    </div>
                    <div class="info-item">
                        <span class="info-label">Customer Address:</span>
                        <div class="address-value">${item.userInfo.address}</div>
                    </div>
                </div> 
                <div class="card-footer border-0 shadow-none bg-transparent p-0 m-1 d-flex align-items-center justify-content-around">
                    <button type="button" onclick="TrackOrder('${item.docid}')" class="btn btn-info shadow-none rounded-0 btn-sm" data-bs-toggle='modal' data-bs-target='#productTrack'>
                        <i class="fas fa-eye fa-sm" ></i> Track
                    </button>  
                    <button type="button" id="button-complete-${item.docid}" class="btn hover-buttons d-none btn-success btn-sm border-0 shadow-none rounded-0" onclick="clickToCompleteOrder('${item.docid}', this.id)">
                        Complete
                    </button>
                    <button type="button"  id="button-cancel-${item.docid}" class="btn hover-buttons d-none btn-warning btn-sm border-0 shadow-none rounded-0" onclick="clickToCancelOrder('${item.docid}', this.id)">
                        Cancel
                    </button>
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

function clickToCompleteOrder(id, btnid) {
    var orderstatus = 'Completed';
    document.getElementById(btnid).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin "></i>';
    firebase.firestore().collection('HKSOrders').doc(id).update({
        orderStatus: orderstatus
    }).then(() => {
        document.getElementById(btnid).innerHTML = 'Complete';
        document.getElementById(`${id}-trackstatus`).innerHTML = `<strong>Track Status :</strong>
        <span class="badge p-1 rounded-1 
            ${orderstatus === 'Cancelled' ? 'text-bg-danger' :
                (orderstatus === 'Completed' ? 'text-bg-success' : 'text-bg-warning')}">
            ${orderstatus}
        </span>`;
    })
}

function clickToCancelOrder(id, btnid) {
    var orderstatus = 'Cancelled';
    document.getElementById(btnid).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin "></i>';
    firebase.firestore().collection('HKSOrders').doc(id).update({
        orderStatus: orderstatus
    }).then(() => {
        document.getElementById(btnid).innerHTML = 'Cancel';
        document.getElementById(`${id}-trackstatus`).innerHTML = `<strong>Track Status :</strong>
        <span class="badge p-1 rounded-1 
            ${orderstatus === 'Cancelled' ? 'text-bg-danger' :
                (orderstatus === 'Completed' ? 'text-bg-success' : 'text-bg-warning')}">
            ${orderstatus}
        </span>`;
    })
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
        n && firebase.firestore().collection("HKSOrders").doc(id).delete()
            .then(function () {
                $("#update-product").modal('hide');
                document.getElementById(`${id}-update_delete`).remove();
                swal("Successfull", "Product Deleted ", "success");
            })

    })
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

function copyorderId(id, text) {
    console.log(id, text);
    if (id) {
        document.getElementById(id).classList.remove('fa-copy');
        document.getElementById(id).classList.add('fa-check');
    }
    navigator.clipboard.writeText(text)

    setTimeout(() => {
        document.getElementById(id).classList.remove('fa-check');
        document.getElementById(id).classList.add('fa-copy');
    }, 1000)
}


async function TrackOrder(id) {
    $("#renderPorductTracking").empty();

    try {
        const doc = await firebase.firestore().collection("HKSOrders").doc(id).get();
        $("#renderPorductTracking").append(`
        <div class="card border-0 rounded-0">
            <div class="card-body">
                <figure class="d-flex align-items-center justify-content-start">
                    <div>
                        <img src="${doc.data().images[0]}"
                            style="width: 75px; height: 75px; border-radius: 10px;" alt="">
                    </div>
                    <div class="text-start">
                        <h6 class="mx-3" style="font-size: 12px; font-weight: 400;">
                            <strong>${doc.data().name} </strong>
                        </h6>
                        <h6 class="mx-3">
                            <strong> Price :</strong> Rs. ${doc.data().productPayPrice}.00 
                        </h6>
                    </div>
                </figure>
            </div>
        </div>
        <hr>
        <div class="card rounded-0 shadow-none border-0">
            <div class="card-body">
                <div class="mb-3 mt-2 text-start ">
                    <h5>User Info :</h5>
                </div>
                <div class="info-item">
                    <span class="info-label">User ID:</span>
                    <span class="info-value">${doc.data().userDocID}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">Customer Name:</span>
                    <span class="info-value">${doc.data().userInfo.firstName} ${doc.data().userInfo.lastName}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">Phone Number:</span>
                    <span class="info-value">${doc.data().userInfo.phoneNumber}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">WhatsApp Number:</span>
                    <span class="info-value">${doc.data().userInfo.whatsappNumber}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">Address:</span>
                    <span class="info-value">${doc.data().userInfo.address}</span>
                </div>
            </div>
            <hr>
        </div>
        <div class="card rounded-0 shadow-none border-0">
            <div class="card-body"> 
                <div class="mb-3 mt-2 text-start ">
                    <h5>Order Details :</h5>
                </div>
                <div class="info-item">
                    <span class="info-label">Order ID:</span>
                    <span class="info-value">${doc.data().orderList.order_id}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">Transaction ID:</span>
                    <span class="info-value">${doc.data().orderList.transationId || ''}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">Payment ID:</span>
                    <span class="info-value">${doc.data().orderList.paymentId || ''}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">Payment:</span>
                    <span class="info-value">Rs. ${doc.data().orderList.payment}.00</span>
                </div> 
                <div class="info-item">
                    <span class="info-label">Payment Mode :</span>
                    <span class="info-value">${doc.data().mode}</span>
                </div> 
                <div class="card-title text-start" id="${doc.id}-trackstatusproduct">
                    <strong>Track Status :</strong>
                    <span class="badge p-1 rounded-1 
                        ${doc.data().orderStatus === 'Cancelled' ? 'text-bg-danger' :
                (doc.data().orderStatus === 'Completed' ? 'text-bg-success' : 'text-bg-warning')}">
                        ${doc.data().orderStatus}
                    </span>
                </div>
            </div>
        </div>
        <hr>
        <section class="root">
            <div class="text-end d-flex align-items-center justify-content-end">
                <button id="cancelledBtnID${doc.id}" class="btn btn-danger ${doc.data().orderStatus === 'Cancelled' ? 'd-none' : ''} btn-sm shadow-none rounded-0" type="button" onclick="clickToCancelStatusOfProduct('cancelledBtnID${doc.id}', '${doc.id}')" >
                    Cancelled
                </button>
                <div class="dropdown-cente mx-1">
                    <button id="updateProductStatus${doc.id}" class="btn btn-${doc.data().orderStatus === 'Completed' ? 'success' : 'warning'}  btn-sm shadow-none rounded-0 dropdown-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                        ${doc.data().orderStatus}
                    </button>
                    <div id="menu" class="dropdown-menu rounded-0" aria-labelledby="updateProductStatus${doc.id}"> 
                        <div id="ProductStatusItems${doc.id}" class="scroll-order">
                            <input type="button" class="dropdown-item" type="button" value="Processing"/>
                            <input type="button" class="dropdown-item" type="button" value="Shipped"/>
                            <input type="button" class="dropdown-item" type="button" value="Completed"/>
                            <input type="button" class="dropdown-item" type="button" value="Dispatched"/>
                        </div>
                    </div> 
                </div>
                <button class="btn btn-info btn-sm shadow-none rounded-0" type="button" id="updatedProductStatus" onclick="clickToUpdateStatusOfProduct('updateProductStatus${doc.id}', '${doc.id}', this.id )" >
                    <i class="fas fa-check mx-1"></i> Update
                </button>
            </div>
            <div class="text-start">
            <h4 class="mb-3">Tracking
                Details</h4>
            </div> 
            <div class="order-track">
                <div class="order-track-step">
                    <div class="order-track-status">
                        <span class="order-track-status-dot"></span>
                        <span class="order-track-status-line"></span>
                    </div>
                    <div class="order-track-text text-start">
                        <div class="order-track-text-stat">Product Ordered
                        </div>
                        <div class="order-track-text-sub">
                            ${moment(doc.data().date.toDate()).format('ll').split(',')[0]}
                        </div>
                    </div>
                </div>
                <div class="order-track-step">
                    <div class="order-track-status">
                        <span class="order-track-status-dot"></span>
                        <span class="order-track-status-line"></span>
                    </div>
                    <div class="order-track-text text-start">
                        <div class="order-track-text-stat"> Shipped Date
                        </div>
                        <div class="order-track-text-sub">
                            ${doc.data().shippingDates.from} - ${doc.data().shippingDates.to}
                        </div>
                    </div>
                </div>
                <div class="order-track-step">
                    <div class="order-track-status">
                        <span class="order-track-status-dot"></span>
                        <span class="order-track-status-line"></span>
                    </div>
                    <div class="order-track-text  text-start">
                        <div class="order-track-text-stat"> (Estimated) Delivered By
                         <span style="font-size:10px;">${doc.data().userInfo.address}</span></div>
                        <div class="order-track-text-sub">  
                            ${doc.data().deliveryDates.from} - ${doc.data().deliveryDates.to}
                        </div>
                    </div>
                </div>
            </div>
        </section>
    `);
        $(`#ProductStatusItems${doc.id}`).on('click', '.dropdown-item', function (e) {
            document.getElementById(`updateProductStatus${doc.id}`).innerText = `${e.target.value}`;
            $(`#updateProductStatus${doc.id}`).dropdown('toggle');
            console.log(e.target.value);
        });
    } catch (error) {
        console.error('Error fetching data from Firestore:', error);
    }
}
function clickToCancelStatusOfProduct(buttonId, docId) {
    document.getElementById(buttonId).innerHTML = '<i class="fas fa-spinner fa-spin" ></i>';
    const newStatus = 'Cancelled';
    console.log('Updating status to:', newStatus);
    firebase.firestore().collection('HKSOrders').doc(docId).update({
        orderStatus: 'Cancelled'
    }).then(() => {
        document.getElementById(buttonId).innerHTML = 'Cancelled';
        $(`#${docId}-trackstatusproduct`).html(`
            <strong>Track Status :</strong>
            <span class="badge p-1 rounded-1 ${getStatusClass(newStatus)}">
                ${newStatus}
            </span>
        `);

        $(`#${docId}-trackstatus`).html(`
            <strong>Track Status :</strong>
            <span class="badge p-1 rounded-1 ${getStatusClass(orderstatus)}">
                ${orderstatus}
            </span>
        `);
    })
}

function clickToUpdateStatusOfProduct(buttonId, docId, cureBtn) {
    document.getElementById(cureBtn).innerHTML = '<i class="fas fa-spinner fa-spin" ></i>';
    const newStatus = document.getElementById(buttonId).innerText;
    console.log('Updating status to:', newStatus);
    firebase.firestore().collection('HKSOrders').doc(docId).update({
        orderStatus: newStatus
    }).then(() => {
        document.getElementById(cureBtn).innerHTML = '<i class="fas fa-check mx-1"></i> Update';
        $(`#${docId}-trackstatusproduct`).html(`
            <strong>Track Status :</strong>
            <span class="badge p-1 rounded-1 ${getStatusClass(newStatus)}">
                ${newStatus}
            </span>
        `);

        $(`#${docId}-trackstatus`).html(`
            <strong>Track Status :</strong>
            <span class="badge p-1 rounded-1 ${getStatusClass(orderstatus)}">
                ${orderstatus}
            </span>
        `);

    })
    // Perform update operation here using newStatus and docId
}


function getStatusClass(status) {
    switch (status) {
        case 'Cancelled':
            return 'text-bg-danger';
        case 'Completed':
            return 'text-bg-info';
        case 'Dispatched':
            return 'text-bg-success';
        default:
            return 'text-bg-warning';
    }
}

function clickToRemoveItemOfComboQuantity(index) {
    comboQuantityArray.splice(index, 1);
    renderTableComboQuantity(comboQuantityArray);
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

var FilterData = {
    mode: '',
    name: '',
    orderStatus: '',
    date: {
        from: '',
        to: '',
    },
    productStatus : '',
};
var orderModes = [];
var orderStatus = [];
var orderNames = [];
var productStatus = ['In Stock', 'Out of Stock'];

function FilterProductOrdersShow() {

    orderModes = [];
    orderStatus = [];
    orderNames = [];


    firebase.firestore().collection('HKSOrders').orderBy("name", "asc").get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {

            if (!orderModes.includes(doc.data().mode)) {
                orderModes.push(doc.data().mode);
            }
            if (!orderStatus.includes(doc.data().orderStatus)) {
                orderStatus.push(doc.data().orderStatus);
            }
            if (!orderNames.includes(doc.data().name)) {
                orderNames.push(doc.data().name);
            }

        });
    }).then(() => {
        console.log(orderModes);
        const PRODUCTNAME = [...new Set(orderNames)]
        let PNameContent = []
        PRODUCTNAME.forEach((data) => {
            PNameContent.push(`<input type="button" class="dropdown-item" type="button" value="${data}"/>`)
        })
        $('#productNameItems').empty();
        $('#productNameItems').append(PNameContent.join(""))
        $('#productNameItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdownOrderProductName').innerText = `${e.target.value}`
            $("#dropdownOrderProductName").dropdown('toggle');
            FilterData.name = e.target.value;
            ApplyToFilter()
        })
        $('#searchProductName').on('input', function (e) {
            const searchTerm = e.target.value.toLowerCase();
            const filteredUserTypes = PRODUCTNAME.filter((type) =>
                type.toLowerCase().includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#productNameItems').html(filteredContents.join(''));
        });


        const PRODUCTMODE = [...new Set(orderModes)]
        let pModeContent = []
        PRODUCTMODE.forEach((data) => {
            pModeContent.push(`<input type="button" class="dropdown-item" type="button" value="${data}"/>`)
        })
        $('#modeItems').empty();
        $('#modeItems').append(pModeContent.join(""))
        $('#modeItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdownOrderMode').innerText = `${e.target.value}`
            $("#dropdownOrderMode").dropdown('toggle');
            FilterData.mode = e.target.value;
            ApplyToFilter()
        })
        $('#searchProductMode').on('input', function (e) {
            const searchTerm = e.target.value.toLowerCase();
            const filteredUserTypes = PRODUCTMODE.filter((type) =>
                type.toLowerCase().includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#modeItems').html(filteredContents.join(''));
        });

        const PRODUCTSTATUS = [...new Set(orderStatus)]
        let pStatusContent = []
        PRODUCTSTATUS.forEach((data) => {
            pStatusContent.push(`<input type="button" class="dropdown-item" type="button" value="${data}"/>`)
        })
        $('#statusItems').empty();
        $('#statusItems').append(pStatusContent.join(""))
        $('#statusItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdownStatus').innerText = `${e.target.value}`
            $("#dropdownStatus").dropdown('toggle');
            FilterData.orderStatus = e.target.value;
            ApplyToFilter()
        })
        $('#searchProductStatus').on('input', function (e) {
            const searchTerm = e.target.value.toLowerCase();
            const filteredUserTypes = PRODUCTSTATUS.filter((type) =>
                type.toLowerCase().includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#statusItems').html(filteredContents.join(''));
        });

        let PSContent = []
        productStatus.forEach((data) => {
            PSContent.push(`<input type="button" class="dropdown-item" type="button" value="${data}"/>`)
        })
        $('#productStatusItems').empty();
        $('#productStatusItems').append(PSContent.join(""))
        $('#productStatusItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdownProductStatus').innerText = `${e.target.value}`
            $("#dropdownProductStatus").dropdown('toggle');
            FilterData.productStatus = e.target.value;
            ApplyToFilter()
        })
        $('#searchProductProductStatus').on('input', function (e) {
            const searchTerm = e.target.value.toLowerCase();
            const filteredUserTypes = productStatus.filter((type) =>
                type.toLowerCase().includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#productStatusItems').html(filteredContents.join(''));
        });

    }).catch((error) => {
        // Handle any errors that occur during the retrieval
        console.error("Error getting documents: ", error);
    });

    $("#fromDate").on('change', function () {
        console.log($(this).val());
        document.getElementById('toDate').disabled = false;
        FilterData.date.from = $(this).val();
    })
    $("#toDate").on('change', function () {
        console.log($(this).val());
        FilterData.date.to = $(this).val(); ApplyToFilter()
    })
}


function ApplyToFilter() {
    query = firebase.firestore().collection('HKSOrders').orderBy('date', 'desc')

    Object.keys(FilterData).forEach((key) => {
        if (FilterData[key] !== '') {
            if (key === "date") {
                if (FilterData[key].from && FilterData[key].to) {
                    const From = firebase.firestore.Timestamp.fromDate(new Date(FilterData[key].from))
                    const TO = firebase.firestore.Timestamp.fromDate(new Date(FilterData[key].to))
                    query = query.where("date", ">=", From).where("date", "<=", TO);
                }
            } else {
                query = query.where(key, '==', FilterData[key]);
            }
        }
    });

    query.get().then((querySnapshot) => {
        const data = [];
        querySnapshot.forEach((doc) => {
            data.push(doc.data());
        });
    });
}


function filterProductOrder(id) {
    pagestatus = 0;
    paginationindex = 0;
    originalcollection = [];
    tempcollection = [];
    serNo = 0;
    lastvisible;
    document.getElementById(id).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin"></i>';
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
        $("#filter-popup").modal('hide');
        document.getElementById(id).innerHTML = 'Filter';
        originalcollection[pagestatus] = tempcollection;
        if (tempcollection.length <= 0) {
            document.getElementById('loadingProgress').classList.add('d-none');
            document.getElementById('productCardsDiv').classList.remove('d-none');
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
    })
}


function resetProductOrder(btnid) {
    document.getElementById(btnid).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin"></i>';
    document.getElementById('dropdownOrderProductName').innerText = 'Product Name';
    document.getElementById('dropdownOrderMode').innerText = 'Mode';
    document.getElementById('dropdownStatus').innerText = 'Status';

    FilterData = {
        mode: '',
        name: '',
        orderStatus: '',
        date: {
            from: '',
            to: '',
        },
    };

    query = firebase.firestore().collection('HKSOrders').orderBy('date', 'desc');

    document.getElementById(btnid).innerHTML = 'Reset';
    $("#filter-popup").modal('hide');
    rendercardata();
}

{/* <div class="text-end p-1 d-flex align-items-center justify-content-between"
style="font-size: 12px; border: 1px dashed black;">
<div style="cursor:pointer;">
    <i class="fas fa-copy fa-lg" id="copyorderId${doc.id}" onclick="copyorderId( this.id ,'${doc.data().orderList.order_id}')"></i>
</div>
<div>
    Order Id : <strong> ${doc.data().orderList.order_id}</strong>
</div>
</div> */}